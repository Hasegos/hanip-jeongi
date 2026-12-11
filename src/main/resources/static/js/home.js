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
    stat("wrong", state.wrong.length + "문항");
    showPass();
  }

  /**
   * 합격선 줄 하나의 막대와 점수를 고친다.
   *
   * @param row   합격선 줄
   * @param score 점수(0 ~ 100)
   * @param text  점수 칸의 글
   * @param risk  기준에 못 미치는지
   */
  function passRow(row, score, text, risk) {
    row.hidden = false;
    row.querySelector("progress").value = score;
    row.querySelector("[data-pass-score]").textContent = text;
    row.classList.toggle("pass--risk", risk);
  }

  /**
   * 과목별 정답률을 점수로 보고 합격선까지를 보여 준다. 기능사는 과목 과락이 없어 숨긴다.
   */
  function showPass() {
    const subjects = store.load().subjects;
    const box = document.querySelector("[data-pass]");
    const scores = [];

    box.querySelectorAll("[data-pass-subject]").forEach(function (row) {
      const record = subjects[row.dataset.passSubject];
      row.hidden = !(record && record.solved);
      if (row.hidden) return;
      const score = Math.round(record.correct / record.solved * 100);
      scores.push(score);
      passRow(row, score, score + (score < 40 ? " · 과락 위험" : ""), score < 40);
    });

    box.hidden = !scores.length || store.cert() === "craftsman";
    if (!scores.length) return;
    const average = Math.round(scores.reduce(function (sum, score) { return sum + score; }, 0) / scores.length);
    passRow(box.querySelector("[data-pass-average]"), average,
      average + (average < 60 ? " · " + (60 - average) + "점 부족" : ""), average < 60);
  }

  /**
   * 고른 보기를 채점해 표시하고 풀이를 처음부터 다시 보여 준다.
   *
   * @param number 1부터 센 보기 번호
   */
  function pick(number) {
    if (!picked && !revealed) {
      store.record(picks.dataset.id, number === answer, picks.dataset.subject);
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
    showPass();
    const info = INFO[event.detail];
    Object.keys(info).forEach(function (key) {
      document.querySelector('[data-info="' + key + '"]').textContent = info[key];
    });
  });

  showStats();
})();