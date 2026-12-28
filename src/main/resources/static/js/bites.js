/* bites.js — 21일 진도 칸 (홈 · 3주 계획) */

(function () {
  "use strict";

  const store = window.Hanip.store;

  /**
   * 마친 날은 베어 문 모양으로, 처음으로 끝내지 않은 날은 다음 순서로 표시한다.
   */
  function show() {
    const done = store.load().done;
    document.querySelectorAll("[data-bites]").forEach(function (list) {
      const cells = Array.from(list.querySelectorAll("[data-bite]"));
      const next = cells.find(function (cell) { return done.indexOf(Number(cell.dataset.bite)) < 0; });
      cells.forEach(function (cell) {
        const finished = done.indexOf(Number(cell.dataset.bite)) >= 0;
        cell.classList.toggle("bite--done", finished);
        cell.classList.toggle("bite--next", cell === next);
        cell.setAttribute("aria-label", "Day " + cell.dataset.bite + " " + cell.dataset.name
          + (finished ? ", 완료함" : cell === next ? ", 다음 순서" : ""));
      });
    });
  }

  document.addEventListener("cert:change", show);
  document.addEventListener("plan:done", show);
})();