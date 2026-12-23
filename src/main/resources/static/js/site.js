/* site.js — 머리말의 자격증 전환과 주소 복사 */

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
    // 소개 · 약관 화면에는 안내 글이 없다
    if (notice) {
      notice.hidden = cert === "industrial";
      notice.textContent = notice.hidden ? "" : NAMES[cert] + " 콘텐츠는 준비 중이에요." +
        (notice.dataset.noticeSuffix === undefined ? " 아래는 산업기사 화면이에요." : notice.dataset.noticeSuffix);
    }

    document.dispatchEvent(new CustomEvent("cert:change", { detail: cert }));
  }

  document.addEventListener("DOMContentLoaded", function () {
    document.querySelectorAll(".keys").forEach(function (box) {
      if (box.hasAttribute("data-keys")) return;
      window.Hanip.keyLine(box, Array.from(box.children, function (key) { return key.textContent; }).join(" "));
    });
    // 나중에 그려지는 버튼(모의고사 결과)도 받도록 문서에서 한 번에 받는다
    document.addEventListener("click", function (event) {
      const button = event.target.closest("[data-copy]");
      if (!button) return;
      navigator.clipboard.writeText(button.dataset.copy)
        .then(function () { button.textContent = "복사했어요"; })
        .catch(function () { button.textContent = button.dataset.copy; });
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