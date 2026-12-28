/* theory.js — 이론 페이지 */

(function () {
  "use strict";

  const store = window.Hanip.store;
  const api = window.Hanip.api;
  const figure = document.querySelector("[data-figure]");
  const pageCerts = document.querySelector("main").dataset.pageCerts.split(" ");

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
   * @returns 자격증에 맞는 문제만 남기고 그 수를 돌려주는 함수
   */
  function setUpGroup(group) {
    const all = Array.from(group.querySelectorAll(".question"));
    const count = group.querySelector("[data-quiz-count]");
    const next = group.querySelector("[data-next-question]");
    let questions = all;
    let current = 0;

    /**
     * n번째 문제만 보이고 순번을 고친다.
     *
     * @param n 0부터 센 문제 번호
     */
    function show(n) {
      current = n;
      all.forEach(function (question) { question.hidden = question !== questions[n]; });
      count.textContent = (n + 1) + " / " + questions.length;
    }

    all.forEach(setUpQuestion);
    next.addEventListener("click", function () { show((current + 1) % questions.length); });

    return function (cert) {
      questions = all.filter(function (question) {
        return pageCerts.indexOf(cert) < 0 || question.dataset.questionCerts.split(" ").indexOf(cert) >= 0;
      });
      group.hidden = !questions.length;
      next.hidden = questions.length < 2;
      if (questions.length) show(0);
      return questions.length;
    };
  }

  /**
   * 저장된 완료 여부로 Day 버튼을 고친다.
   *
   * @param button Day 버튼
   */
  function showDay(button) {
    const day = Number(button.dataset.day);
    const done = store.load().done.indexOf(day) >= 0;
    button.setAttribute("aria-pressed", String(done));
    button.textContent = done ? "Day " + day + " 완료함" : "Day " + day + " 완료로 표시";
  }

  /**
   * Day 완료 표시를 켜거나 끈다.
   *
   * @param button Day 버튼
   */
  function toggleDay(button) {
    const day = Number(button.dataset.day);
    const state = store.load();
    const at = state.done.indexOf(day);
    if (at < 0) state.done.push(day);
    else state.done.splice(at, 1);
    store.save(state);
    showDay(button);
  }

  /**
   * 그림을 지정한 단계로 넘기고 화면에 보이게 한다.
   *
   * @param step  1부터 센 단계 번호
   * @param block 그림을 맞출 위치 (scrollIntoView 의 block)
   */
  function showStep(step, block) {
    figure.dispatchEvent(new CustomEvent("figure:go", { detail: step - 1 }));
    figure.scrollIntoView({ block: block });
  }

  /**
   * 주소의 #step-N 이 가리키는 그림 단계를 연다.
   */
  function openStep() {
    const found = /^#step-([1-9]\d?)$/.exec(location.hash);
    if (found) showStep(Number(found[1]), "start");
  }

  const groups = Array.from(document.querySelectorAll("[data-quiz-group]")).map(setUpGroup);
  const dayButtons = document.querySelectorAll("[data-day]");
  document.querySelectorAll("[data-like]").forEach(function (button) { api.bindLike(button); });

  if (figure) {
    document.querySelectorAll("[data-jump]").forEach(function (button) {
      button.addEventListener("click", function () { showStep(Number(button.dataset.jump), "nearest"); });
    });
    document.addEventListener("DOMContentLoaded", openStep);
    window.addEventListener("hashchange", openStep);
  }

  dayButtons.forEach(function (button) {
    button.addEventListener("click", function () { toggleDay(button); });
  });
  document.addEventListener("cert:change", function (event) {
    const total = groups.reduce(function (sum, fit) { return sum + fit(event.detail); }, 0);
    const link = document.querySelector("[data-quiz-total]");
    if (link) link.textContent = "문제 " + total + "개 풀기";
    dayButtons.forEach(showDay);
  });
})();