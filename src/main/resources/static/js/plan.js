/* =============================
  plan.js — 8주 계획
  - 주차 탭, Day 완료 표시, 처음으로 끝내지 않은 날의 To-Do.
  - 완료한 Day 는 이 브라우저(localStorage)에 둔다.
  - JS 가 없으면 8주가 모두 보인다.
  ============================= */

(function () {
  "use strict";

  const store = window.Hanip.store;
  const tabs = Array.from(document.querySelectorAll("[data-week-tab]"));
  const weeks = Array.from(document.querySelectorAll("[data-week]"));
  const days = Array.from(document.querySelectorAll("[data-day]"));

  /**
   * 고른 주차만 보인다.
   *
   * @param week 주차 번호 글자
   */
  function showWeek(week) {
    tabs.forEach(function (tab) {
      const on = tab.dataset.weekTab === week;
      tab.setAttribute("aria-pressed", String(on));
      tab.classList.toggle("btn--primary", on);
    });
    weeks.forEach(function (section) { section.hidden = section.dataset.week !== week; });
  }

  /**
   * 저장된 완료 여부로 버튼, 주차별 개수, To-Do 를 고친다.
   *
   * @returns 처음으로 끝내지 않은 Day 줄. 모두 끝냈으면 undefined
   */
  function showDone() {
    const done = store.load().done;
    const todo = days.find(function (day) { return done.indexOf(Number(day.dataset.day)) < 0; });
    days.forEach(function (day) {
      const finished = done.indexOf(Number(day.dataset.day)) >= 0;
      const button = day.querySelector("[data-done]");
      button.setAttribute("aria-pressed", String(finished));
      button.textContent = finished ? "완료함" : "완료로 표시";
      day.querySelector("[data-todo]").hidden = day !== todo;
    });
    weeks.forEach(function (section, n) {
      const count = section.querySelectorAll('[data-done][aria-pressed="true"]').length;
      tabs[n].querySelector("[data-week-count]").textContent =
        count + "/" + section.querySelectorAll("[data-day]").length;
    });
    return todo;
  }

  /**
   * Day 완료 표시를 켜거나 끈다.
   *
   * @param number Day 번호
   */
  function toggle(number) {
    const state = store.load();
    const at = state.done.indexOf(number);
    if (at < 0) state.done.push(number);
    else state.done.splice(at, 1);
    store.save(state);
    showDone();
  }

  days.forEach(function (day) {
    const button = day.querySelector("[data-done]");
    button.hidden = false;
    button.addEventListener("click", function () { toggle(Number(day.dataset.day)); });
  });
  tabs.forEach(function (tab) {
    tab.addEventListener("click", function () { showWeek(tab.dataset.weekTab); });
  });

  const todo = showDone();
  const target = days.find(function (day) { return "#" + day.id === location.hash; });
  const first = target || todo || days[0];
  document.querySelector("[data-week-tabs]").hidden = false;
  showWeek(first.closest("[data-week]").dataset.week);
  if (target) target.scrollIntoView();
})();
