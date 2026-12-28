/* mock-list.js — 모의고사 목록에 풀던 시험과 내 최근 결과를 채운다 */

(function () {
  "use strict";

  /**
   * 풀던 시험이 있으면 남은 시간을 글로 돌려준다.
   *
   * @param n       회차
   * @param minutes 시험 시간(분)
   * @returns 보일 글. 풀던 시험이 없으면 빈 글자
   */
  function runText(n, minutes) {
    let run;
    try {
      run = JSON.parse(localStorage.getItem("hanip.mock." + n));
    } catch (e) {
      return "";
    }
    if (!run || !Number.isInteger(run.startedAt) || !Number.isInteger(run.index)) return "";
    const left = Math.ceil(minutes - (Date.now() - run.startedAt) / 60000);
    return left > 0 ? "푸는 중 · 남은 시간 " + left + "분" : "시간이 끝났어요 · 열면 채점해요";
  }

  /**
   * 회차마다 풀던 시험, 최근 결과, 미응시 중 하나를 보여 준다.
   */
  function showRecords() {
    const mocks = window.Hanip.store.load().mocks;
    document.querySelectorAll("[data-mock]").forEach(function (row) {
      const record = mocks[row.dataset.mock];
      const running = runText(row.dataset.mock, Number(row.dataset.minutes));
      row.querySelector("[data-mock-record]").textContent = running || (record
        ? "최근 " + record.avg + "점 " + (record.pass ? "합격" : "불합격") + " · " + record.date : "미응시");
    });
  }

  document.addEventListener("cert:change", showRecords);
  window.addEventListener("pageshow", showRecords);
  window.setInterval(showRecords, 30000);
})();