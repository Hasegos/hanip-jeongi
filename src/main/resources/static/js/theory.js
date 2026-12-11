/* =============================
  theory.js — 이론 페이지
  - 좁은 화면의 설명 | 문제 탭, 문제 패널(한 문제씩 채점), 풀이에서 그림 단계로 이동, Day 완료 표시.
  - 추천과 첫 답은 서버에 남기고 풀이 현황을 받는다.
  - JS 가 없으면 설명과 문제가 모두 보인다.
  ============================= */

(function () {
  "use strict";

  const store = window.Hanip.store;
  const figure = document.querySelector("[data-figure]");
  const tabs = document.querySelectorAll("[data-tab]");
  const questions = document.querySelectorAll(".question");
  const count = document.querySelector("[data-quiz-count]");
  const nextButton = document.querySelector("[data-next-question]");
  const dayButton = document.querySelector("[data-day]");
  const day = Number(dayButton.dataset.day);
  let current = 0;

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
   * n번째 문제만 보이고 순번을 고친다.
   *
   * @param n 0부터 센 문제 번호
   */
  function showQuestion(n) {
    current = n;
    questions.forEach(function (question, m) { question.hidden = m !== n; });
    count.textContent = (n + 1) + " / " + questions.length;
  }

  /**
   * 서버에 POST 하고 JSON 응답을 받는다.
   *
   * @param url  API 주소
   * @param body 보낼 값. 없으면 본문 없이 보낸다
   * @returns 응답 JSON 을 담은 Promise. 실패 응답이면 거절한다
   */
  function post(url, body) {
    const options = { method: "POST" };
    if (body) {
      options.headers = { "Content-Type": "application/json" };
      options.body = JSON.stringify(body);
    }
    return fetch(url, options).then(function (response) {
      if (!response.ok) throw new Error(response.status);
      return response.json();
    });
  }

  /**
   * 고른 답을 서버에 남기고, 푼 사람이 충분하면 풀이 현황을 보여 준다.
   *
   * @param question 문제 하나를 담은 요소
   * @param pick     1부터 센 보기 번호
   */
  function sendAnswer(question, pick) {
    post("/api/question/" + encodeURIComponent(question.dataset.id) + "/answer", { pick: pick })
      .then(function (result) {
        if (result.solved === null) return;
        question.querySelector("[data-solve]").textContent =
          result.solved + "명이 풀었고 " + result.rate + "%가 맞혔다";
      })
      .catch(function () {});
  }

  /**
   * 추천 버튼에 켜고 끄는 동작을 붙인다.
   *
   * @param button 추천 버튼
   */
  function setUpLike(button) {
    const message = button.parentElement.querySelector("[data-like-message]");
    button.addEventListener("click", function () {
      button.disabled = true;
      message.textContent = "";
      post(button.dataset.like)
        .then(function (result) {
          button.setAttribute("aria-pressed", String(result.liked));
          button.querySelector("[data-like-count]").textContent = result.count;
        })
        .catch(function () { message.textContent = "지금은 반영할 수 없다"; })
        .finally(function () { button.disabled = false; });
    });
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
        store.record(question.dataset.id, n + 1 === answer);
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

  tabs.forEach(function (tab) {
    tab.addEventListener("click", function () { showTab(tab.dataset.tab); });
  });
  document.querySelector(".split").classList.add("split--tabbed");
  showTab("text");

  questions.forEach(setUpQuestion);
  document.querySelectorAll("[data-like]").forEach(setUpLike);
  nextButton.hidden = false;
  nextButton.addEventListener("click", function () { showQuestion((current + 1) % questions.length); });
  showQuestion(0);

  document.querySelectorAll("[data-jump]").forEach(function (button) {
    button.addEventListener("click", function () {
      figure.dispatchEvent(new CustomEvent("figure:go", { detail: Number(button.dataset.jump) - 1 }));
      figure.scrollIntoView({ block: "nearest" });
    });
  });

  dayButton.addEventListener("click", toggleDay);
  showDay();
})();