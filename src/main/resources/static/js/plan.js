/* plan.js — 3주 계획 */

(function () {
  "use strict";

  const store = window.Hanip.store;

  /**
   * 자격증 하나의 계획에 주차 탭과 완료 버튼을 붙인다.
   *
   * @param plan 계획 영역
   * @returns 계획을 처음 보일 때 부를 함수
   */
  function setUp(plan) {
    const tabs = Array.from(plan.querySelectorAll("[data-week-tab]"));
    const weeks = Array.from(plan.querySelectorAll("[data-week]"));
    const days = Array.from(plan.querySelectorAll("[data-day]"));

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
      document.dispatchEvent(new CustomEvent("plan:done"));
    }

    days.forEach(function (day) {
      const button = day.querySelector("[data-done]");
      button.hidden = false;
      button.addEventListener("click", function () { toggle(Number(day.dataset.day)); });
    });
    tabs.forEach(function (tab) {
      tab.addEventListener("click", function () { showWeek(tab.dataset.weekTab); });
    });
    plan.querySelector("[data-week-tabs]").hidden = false;

    return function () {
      const todo = showDone();
      const target = days.find(function (day) { return "#day-" + day.dataset.day === location.hash; });
      showWeek((target || todo || days[0]).closest("[data-week]").dataset.week);
      if (target) target.scrollIntoView();
    };
  }

  const plans = Array.from(document.querySelectorAll("[data-plan]")).map(function (plan) {
    return { certs: plan.dataset.certs, open: setUp(plan) };
  });
  document.addEventListener("cert:change", function (event) {
    plans.forEach(function (plan) { if (plan.certs === event.detail) plan.open(); });
  });
  document.querySelectorAll("[data-bite]").forEach(function (cell) {
    cell.addEventListener("click", function (event) {
      event.preventDefault();
      history.replaceState(null, "", "#day-" + cell.dataset.bite);
      plans.forEach(function (plan) { if (plan.certs === store.cert()) plan.open(); });
    });
  });
})();