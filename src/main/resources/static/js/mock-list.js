/* mock-list.js — 모의고사 목록에 내 최근 결과를 채운다 */

(function () {
  "use strict";

  document.addEventListener("cert:change", function () {
    const mocks = window.Hanip.store.load().mocks;
    document.querySelectorAll("[data-mock]").forEach(function (row) {
      const record = mocks[row.dataset.mock];
      row.querySelector("[data-mock-record]").textContent = record
        ? "최근 " + record.avg + "점 " + (record.pass ? "합격" : "불합격") + " · " + record.date : "미응시";
    });
  });
})();