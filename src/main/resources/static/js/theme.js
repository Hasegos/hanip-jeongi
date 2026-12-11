/* =============================
  theme.js — 밝은 · 어두운 화면 전환
  - 고른 값은 이 브라우저(localStorage)에만 둔다. 고르지 않았으면 기기 설정을 따른다.
  - 화면을 그리기 전에 적용해야 깜빡이지 않아서 head 에서 바로 실행한다.
  ============================= */

(function () {
  "use strict";

  const KEY = "hanip.theme";
  const root = document.documentElement;

  try {
    const saved = localStorage.getItem(KEY);
    if (saved === "light" || saved === "dark") root.dataset.theme = saved;
  } catch (e) {
    // 저장소를 쓸 수 없으면 기기 설정을 따른다
  }

  document.addEventListener("DOMContentLoaded", function () {
    document.querySelector("[data-theme-toggle]").addEventListener("click", function () {
      const dark = root.dataset.theme
        ? root.dataset.theme === "dark"
        : window.matchMedia("(prefers-color-scheme: dark)").matches;
      root.dataset.theme = dark ? "light" : "dark";
      try {
        localStorage.setItem(KEY, root.dataset.theme);
      } catch (e) {
        // 저장하지 못해도 이번 화면에는 적용된다
      }
    });
  });
})();