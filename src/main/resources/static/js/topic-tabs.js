/* =============================
  topic-tabs.js — 이론 화면의 큰 그림 | 작동 원리 | 퀴즈 탭 (CS Flow topic-tabs.js)
  - 탭은 주소의 #overview · #visualizer · #quiz 와 맞춘다.
  - JS 가 없으면 세 패널이 모두 보인다.
  ============================= */

(function () {
  "use strict";

  const bar = document.querySelector(".topic-tabs");
  if (!bar) return;
  const buttons = Array.from(bar.querySelectorAll("[data-tab]"));
  const panels = Array.from(document.querySelectorAll(".topic-panel"));

  /**
   * 탭 하나를 연다.
   *
   * @param name 탭 이름
   * @returns 바뀌었으면 true
   */
  function activate(name) {
    const target = buttons.find(function (button) { return button.dataset.tab === name; });
    if (!target || target.getAttribute("aria-selected") === "true") return false;
    buttons.forEach(function (button) {
      const on = button === target;
      button.setAttribute("aria-selected", String(on));
      button.tabIndex = on ? 0 : -1;
    });
    panels.forEach(function (panel) {
      panel.classList.toggle("topic-panel--off", panel.id !== "panel-" + name);
    });
    window.dispatchEvent(new CustomEvent("hanip-viz-pause"));
    return true;
  }

  /**
   * 탭 줄이 화면 위에 붙어 있으면 패널 첫머리로 올린다.
   */
  function scrollToTop() {
    const start = bar.previousElementSibling.getBoundingClientRect().bottom + window.scrollY;
    if (window.scrollY > start) window.scrollTo(0, start);
  }

  buttons.forEach(function (button, i) {
    const name = button.dataset.tab;
    const panel = document.getElementById("panel-" + name);
    button.setAttribute("role", "tab");
    button.id = "tab-" + name;
    button.setAttribute("aria-controls", panel.id);
    panel.setAttribute("role", "tabpanel");
    panel.setAttribute("aria-labelledby", button.id);

    button.addEventListener("click", function () {
      if (!activate(name)) return;
      scrollToTop();
      window.history.pushState(null, "", "#" + name);
    });

    button.addEventListener("keydown", function (event) {
      const step = { ArrowRight: 1, ArrowLeft: -1 }[event.key];
      if (!step) return;
      const next = buttons[(i + step + buttons.length) % buttons.length];
      event.preventDefault();
      event.stopPropagation();
      activate(next.dataset.tab);
      next.focus();
      window.history.replaceState(null, "", "#" + next.dataset.tab);
    });

    const following = buttons[i + 1];
    if (following) {
      const wrap = document.createElement("div");
      wrap.className = "topic-next";
      const go = document.createElement("button");
      go.type = "button";
      go.className = "btn";
      go.textContent = "다음: " + following.dataset.label + " →";
      go.addEventListener("click", function () { following.click(); });
      wrap.appendChild(go);
      panel.appendChild(wrap);
    }
  });

  window.addEventListener("popstate", function () {
    activate(window.location.hash.slice(1) || buttons[0].dataset.tab);
  });

  bar.querySelector(".topic-tabs__list").setAttribute("role", "tablist");
  bar.classList.add("topic-tabs--on");
  activate(window.location.hash.slice(1)) || activate(buttons[0].dataset.tab);
})();