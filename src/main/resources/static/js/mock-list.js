/* mock-list.js — 모의고사 목록에 내 최근 결과를 채운다 */

(function () {
  "use strict";

  const mocks = window.Hanip.store.load().mocks;
  document.querySelectorAll("[data-mock]").forEach(function (row) {
    const record = mocks[row.dataset.mock];
    if (!record) return;
    row.querySelector("[data-mock-record]").textContent =
      "최근 " + record.avg + "점 " + (record.pass ? "합격" : "불합격") + " · " + record.date;
  });
})();