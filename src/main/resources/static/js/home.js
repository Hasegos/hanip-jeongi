/* =============================
  home.js — 홈: 첫 화면 문제 채점, 내 학습 현황, 자격증별 시험 정보
  - 답을 고르지 않아도 마지막 단계에서는 정답을 표시한다.
  - 정답이 한 번 보인 뒤에 고른 답은 기록하지 않는다.
  ============================= */

(function () {
  "use strict";

  const store = window.Hanip.store;
  const figure = document.querySelector("[data-figure]");
  const picks = figure.querySelector(".picks");
  const buttons = picks.querySelectorAll("[data-pick]");
  const message = figure.querySelector(".picks__msg");
  const answer = Number(picks.dataset.answer);
  const INFO = {
    craftsman: { count: "4지선다 60문항", time: "60분", pass: "60점 이상", cut: "없음" },
    industrial: { count: "4지선다 100문항", time: "150분", pass: "평균 60점 이상", cut: "과목 40점 미만" },
    engineer: { count: "4지선다 100문항", time: "150분", pass: "평균 60점 이상", cut: "과목 40점 미만" },
  };
  let picked = 0;
  let revealed = false;

  /**
   * 학습 현황 칸 하나의 글자를 바꾼다.
   *
   * @param name 칸의 data-stat 값
   * @param text 보여 줄 글
   */
  function stat(name, text) {
    document.querySelector('[data-stat="' + name + '"]').textContent = text;
  }

  /**
   * 시험일까지 남은 날을 글로 바꾼다.
   *
   * @param exam 시험일(YYYY-MM-DD). 정하지 않았으면 빈 글자
   * @returns 남은 날을 담은 글
   */
  function dday(exam) {
    if (!exam) return "시험일 미정";
    const days = Math.round((new Date(exam + "T00:00:00") - new Date().setHours(0, 0, 0, 0)) / 86400000);
    return days < 0 ? "지난 날짜" : days + "일";
  }

  /**
   * 저장된 기록으로 학습 현황을 채운다.
   */
  function showStats() {
    const state = store.load();
    stat("done", state.done.length + " / 56일");
    stat("solved", state.solved + "문항");
    stat("rate", state.solved ? Math.round(state.correct / state.solved * 100) + "%" : "-");
    stat("dday", dday(state.exam));
    document.querySelector("progress").value = state.done.length;
    document.querySelector("[data-exam]").value = state.exam;
  }

  /**
   * 고른 보기를 채점해 표시하고 풀이를 처음부터 다시 보여 준다.
   *
   * @param number 1부터 센 보기 번호
   */
  function pick(number) {
    if (!picked && !revealed) {
      store.record(picks.dataset.id, number === answer);
      showStats();
    }
    picked = number;

    buttons.forEach(function (button, n) {
      button.classList.toggle("picks__button--answer", n + 1 === answer);
      button.classList.toggle("picks__button--wrong", n + 1 === picked && picked !== answer);
    });
    message.textContent = picked === answer
      ? "맞다. 그림으로 풀이를 확인한다."
      : "틀렸다. 답은 " + "①②③④"[answer - 1] + "이다. 그림으로 풀이를 다시 본다.";

    figure.dispatchEvent(new CustomEvent("figure:replay"));
  }

  buttons.forEach(function (button, n) {
    button.addEventListener("click", function () { pick(n + 1); });
  });

  figure.addEventListener("figure:step", function (event) {
    revealed = revealed || event.detail.last;
    if (!picked) buttons[answer - 1].classList.toggle("picks__button--answer", event.detail.last);
  });

  document.querySelector("[data-exam]").addEventListener("change", function (event) {
    const state = store.load();
    state.exam = event.target.value;
    store.save(state);
    showStats();
  });

  document.addEventListener("cert:change", function (event) {
    const info = INFO[event.detail];
    Object.keys(info).forEach(function (key) {
      document.querySelector('[data-info="' + key + '"]').textContent = info[key];
    });
  });

  showStats();
})();