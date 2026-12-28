/* home.js — 홈: 내 학습 현황, 자격증별 시험 정보 */

(function () {
  "use strict";

  const store = window.Hanip.store;
  const INFO = {
    craftsman: { count: "4지선다 60문항", time: "60분", pass: "60점 이상", cut: "없음", mock: "60문항 60분" },
    industrial: { count: "4지선다 100문항", time: "150분", pass: "평균 60점 이상", cut: "과목 40점 미만", mock: "100문항 150분" },
    engineer: { count: "4지선다 100문항", time: "150분", pass: "평균 60점 이상", cut: "과목 40점 미만", mock: "100문항 150분" },
  };

  const MOCKS = {
    craftsman: { base: 200, minutes: 60 },
    industrial: { base: 0, minutes: 150 },
    engineer: { base: 100, minutes: 150 },
  };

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
   * 모의고사 결과를 회차 순서로 한 줄 글로 바꾼다.
   *
   * @param mocks 회차별 결과 { 회차: { avg, pass } }
   * @returns 예: "1회 68점 합격, 2회 52점 불합격". 응시한 적이 없으면 "미응시"
   */
  function mockText(mocks) {
    const done = Object.keys(mocks).sort(function (a, b) { return a - b; });
    return done.length ? done.map(function (n) {
      return n % 100 + "회 " + mocks[n].avg + "점 " + (mocks[n].pass ? "합격" : "불합격");
    }).join(", ") : "미응시";
  }

  /**
   * 시험일까지 남은 날을 글로 바꾼다.
   *
   * @param exam 시험일(YYYY-MM-DD). 정하지 않았으면 빈 글자
   * @returns 남은 날을 담은 글
   */
  function dday(exam) {
    if (!exam) return "";
    const days = Math.round((new Date(exam + "T00:00:00") - new Date().setHours(0, 0, 0, 0)) / 86400000);
    return days < 0 ? "지난 날짜예요" : days ? days + "일 남았어요" : "오늘이에요";
  }

  /**
   * 저장된 기록으로 학습 현황을 채운다.
   */
  function showStats() {
    const state = store.load();
    const total = document.querySelectorAll("[data-bites]:not([hidden]) [data-bite]").length;
    const done = state.done.filter(function (day) { return day >= 1 && day <= total; }).length;
    stat("done", done + " / " + total + "일");
    stat("solved", state.solved + "문항");
    stat("rate", state.solved ? Math.round(state.correct / state.solved * 100) + "%" : "-");
    stat("dday", dday(state.exam));
    document.querySelector("[data-records]").hidden = !state.solved && !Object.keys(state.mocks).length;
    document.querySelector("[data-exam]").value = state.exam;
    stat("wrong", state.wrong.length + "문항");
    stat("mock", mockText(state.mocks));
    showRun();
    showNext();
    showPass();
  }

  /**
   * 풀던 모의고사가 있으면 가장 앞 회차로 가는 링크를 보인다.
   */
  function showRun() {
    const mocks = MOCKS[store.cert()];
    const link = document.querySelector("[data-run]");
    let round = 1;
    let left = null;
    while (round < 100 && (left = store.runLeft(mocks.base + round, mocks.minutes)) === null) round++;
    link.hidden = left === null;
    if (left === null) return;
    link.href = "/mock/" + (mocks.base + round) + "/";
    link.querySelector("[data-run-label]").textContent = left ? "풀던 모의고사, 남은 시간 " + left + "분" : "시간이 끝난 모의고사";
    link.querySelector("[data-run-title]").textContent = "모의고사 " + round + "회 " + (left ? "이어서 풀기" : "채점 결과 보기");
  }

  /**
   * 다음에 할 Day 로 가는 링크를 고친다.
   */
  function showNext() {
    const day = document.querySelector("[data-bites]:not([hidden]) .bite--next");
    const link = document.querySelector("[data-next-day]");
    link.href = day ? day.getAttribute("href") : "/plan/";
    link.querySelector("[data-next-label]").textContent = day ? "다음 순서, Day " + day.dataset.bite : "3주 계획";
    link.querySelector("[data-next-title]").textContent = day ? day.dataset.name : "21일을 모두 마쳤어요";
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
   * 과목별 정답률로 합격선까지를 보여 준다. 20문항을 풀기 전에는 점수 대신 푼 수를 보인다.
   * 제어공학은 기사에서만 회로이론과 한 과목으로 합쳐 넣는다.
   */
  function showPass() {
    const engineer = store.cert() === "engineer";
    const subjects = store.load().subjects;
    const box = document.querySelector("[data-pass]");
    const scores = [];
    let few = false;

    if (engineer && subjects.control) {
      const circuits = subjects.circuits || { solved: 0, correct: 0 };
      subjects.circuits = {
        solved: circuits.solved + subjects.control.solved,
        correct: circuits.correct + subjects.control.correct,
      };
    }
    delete subjects.control;
    box.querySelector('[data-pass-subject="circuits"] [data-pass-name]').textContent =
      engineer ? "회로이론 및 제어공학" : "회로이론";

    box.querySelectorAll("[data-pass-subject]").forEach(function (row) {
      const record = subjects[row.dataset.passSubject];
      row.hidden = !(record && record.solved);
      if (row.hidden) return;
      if (!store.enough(record.solved)) {
        few = true;
        passRow(row, 0, record.solved + "문항 풀이", false);
        return;
      }
      const score = Math.round(record.correct / record.solved * 100);
      scores.push(score);
      passRow(row, score, score + (score < 40 ? ", 과락 위험" : ""), score < 40);
    });

    box.hidden = !few && !scores.length || store.cert() === "craftsman";
    box.querySelector("[data-pass-few]").hidden = !few;
    box.querySelector("[data-pass-average]").hidden = !scores.length;
    if (!scores.length) return;
    const average = Math.round(scores.reduce(function (sum, score) { return sum + score; }, 0) / scores.length);
    passRow(box.querySelector("[data-pass-average]"), average,
      average + (average < 60 ? ", " + (60 - average) + "점 부족" : ""), average < 60);
  }

  document.querySelector("[data-exam]").addEventListener("change", function (event) {
    const state = store.load();
    state.exam = event.target.value;
    store.save(state);
    showStats();
  });

  document.addEventListener("cert:change", function (event) {
    showStats();
    const info = INFO[event.detail];
    Object.keys(info).forEach(function (key) {
      document.querySelector('[data-info="' + key + '"]').textContent = info[key];
    });
  });
  window.addEventListener("pageshow", function (event) { if (event.persisted) showStats(); });
})();