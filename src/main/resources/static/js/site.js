/* =============================
  site.js — 머리말의 자격증 전환과 주소 복사
  - 바뀌면 document 에 cert:change 를 알린다.
  - data-copy 버튼은 그 값을 클립보드에 복사한다.
  - 처음 값은 화면별 스크립트가 듣기 시작한 뒤(DOMContentLoaded)에 알린다.
  ============================= */

(function () {
  "use strict";

  const store = window.Hanip.store;
  const NAMES = { craftsman: "전기기능사", engineer: "전기기사" };

  /**
   * 고른 자격증을 머리말과 안내 글에 반영한다.
   *
   * @param cert 자격증 키 (craftsman, industrial, engineer)
   */
  function apply(cert) {
    document.querySelectorAll("[data-cert]").forEach(function (button) {
      button.setAttribute("aria-pressed", String(button.dataset.cert === cert));
    });

    const notice = document.querySelector("[data-cert-notice]");
    notice.hidden = cert === "industrial";
    notice.textContent = notice.hidden ? "" : NAMES[cert] + " 콘텐츠는 준비 중이에요." +
      (notice.dataset.noticeSuffix === undefined ? " 아래는 산업기사 화면이에요." : notice.dataset.noticeSuffix);

    document.dispatchEvent(new CustomEvent("cert:change", { detail: cert }));
  }

  document.addEventListener("DOMContentLoaded", function () {
    document.querySelectorAll("[data-copy]").forEach(function (button) {
      button.addEventListener("click", function () {
        navigator.clipboard.writeText(button.dataset.copy)
          .then(function () { button.textContent = "복사했어요"; })
          .catch(function () { button.textContent = button.dataset.copy; });
      });
    });
    document.querySelectorAll("[data-cert]").forEach(function (button) {
      button.addEventListener("click", function () {
        store.setCert(button.dataset.cert);
        apply(button.dataset.cert);
      });
    });
    apply(store.cert());
  });
})();