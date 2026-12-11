/* =============================
  theory.js — 이론 페이지
  - 좁은 화면의 설명 | 문제 탭(.tabs 가 있는 화면만), 문제 카드(한 문제씩 채점), 풀이에서 그림 단계로 이동, Day 완료 표시.
  - 추천과 첫 답은 서버에 남기고 풀이 현황을 받는다.
  - JS 가 없으면 설명과 문제가 모두 보인다.
  ============================= */

(function () {
  "use strict";

  const store = window.Hanip.store;
  const api = window.Hanip.api;
  const figure = document.querySelector("[data-figure]");
  const tabs = document.querySelectorAll(".tabs__button");
  const dayButton = document.querySelector("[data-day]");
  const day = dayButton ? Number(dayButton.dataset.day) : 0;

  /**
   * 설명 또는 문제 탭을 연다.
   *
   * @param name 탭 이름 (text, quiz)
   */
  function showTab(name) {
    tabs.forEach(function (tab) {
      tab.setAttribute("aria-pressed", String(tab.dataset.tab === name));
    });
    document.querySelectorAll("[data-panel]").forEach(function (panel) {
      panel.classList.toggle("panel--off", panel.dataset.panel !== name);
    });
  }

  /**
   * 고른 답을 서버에 남기고, 푼 사람이 충분하면 풀이 현황을 보여 준다.
   *
   * @param question 문제 하나를 담은 요소
   * @param pick     1부터 센 보기 번호
   */
  function sendAnswer(question, pick) {
    api.post("/api/question/" + encodeURIComponent(question.dataset.id) + "/answer", { pick: pick })
      .then(function (result) {
        question.querySelector("[data-solve]").textContent = api.solveText(result);
      })
      .catch(function () {});
  }

  /**
   * 문제 하나에 채점 동작을 붙인다. 처음 고른 답만 채점한다.
   *
   * @param question 문제 하나를 담은 요소
   */
  function setUpQuestion(question) {
    const answer = Number(question.dataset.answer);
    const details = question.querySelector("details");
    const buttons = question.querySelectorAll("[data-pick]");
    details.hidden = true;

    buttons.forEach(function (button, n) {
      button.addEventListener("click", function () {
        if (question.dataset.done) return;
        question.dataset.done = "true";
        store.record(question.dataset.id, n + 1 === answer, question.dataset.subject);
        sendAnswer(question, n + 1);

        buttons[answer - 1].classList.add("choices__item--right");
        buttons[answer - 1].querySelector(".choices__tag").textContent = "정답";
        if (n + 1 !== answer) {
          button.classList.add("choices__item--wrong");
          button.querySelector(".choices__tag").textContent = "내 답";
        }
        details.hidden = false;
        details.open = true;
      });
    });
  }

  /**
   * 문제 카드 하나에서 한 문제씩 보여 준다.
   *
   * @param group 문제 카드
   */
  function setUpGroup(group) {
    const questions = group.querySelectorAll(".question");
    const count = group.querySelector("[data-quiz-count]");
    const next = group.querySelector("[data-next-question]");
    let current = 0;

    /**
     * n번째 문제만 보이고 순번을 고친다.
     *
     * @param n 0부터 센 문제 번호
     */
    function show(n) {
      current = n;
      questions.forEach(function (question, m) { question.hidden = m !== n; });
      count.textContent = (n + 1) + " / " + questions.length;
    }

    questions.forEach(setUpQuestion);
    next.hidden = questions.length < 2;
    next.addEventListener("click", function () { show((current + 1) % questions.length); });
    show(0);
  }

  /**
   * 저장된 완료 여부로 Day 버튼을 고친다.
   */
  function showDay() {
    const done = store.load().done.indexOf(day) >= 0;
    dayButton.setAttribute("aria-pressed", String(done));
    dayButton.textContent = done ? "Day " + day + " 완료함" : "Day " + day + " 완료로 표시";
  }

  /**
   * Day 완료 표시를 켜거나 끈다.
   */
  function toggleDay() {
    const state = store.load();
    const at = state.done.indexOf(day);
    if (at < 0) state.done.push(day);
    else state.done.splice(at, 1);
    store.save(state);
    showDay();
  }

  if (tabs.length) {
    tabs.forEach(function (tab) {
      tab.addEventListener("click", function () { showTab(tab.dataset.tab); });
    });
    document.querySelector(".split").classList.add("split--tabbed");
    showTab("text");
  }

  document.querySelectorAll("[data-quiz-group]").forEach(setUpGroup);
  document.querySelectorAll("[data-like]").forEach(function (button) { api.bindLike(button); });

  document.querySelectorAll("[data-jump]").forEach(function (button) {
    button.addEventListener("click", function () {
      figure.dispatchEvent(new CustomEvent("figure:go", { detail: Number(button.dataset.jump) - 1 }));
      figure.scrollIntoView({ block: "nearest" });
    });
  });

  if (dayButton) {
    dayButton.addEventListener("click", toggleDay);
    showDay();
  }
})();