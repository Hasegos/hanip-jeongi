/* site.js — 머리말의 자격증 전환과 주소 복사 */

(function () {
  "use strict";

  const store = window.Hanip.store;
  const NAMES = { craftsman: "전기기능사", industrial: "전기산업기사", engineer: "전기기사" };

  /**
   * 공백으로 나눈 자격증 목록에 고른 자격증이 있는지 본다.
   *
   * @param certs 자격증 목록 글자
   * @param cert  자격증 키
   * @returns 있으면 true
   */
  function includes(certs, cert) {
    return certs.split(" ").indexOf(cert) >= 0;
  }

  /**
   * 고른 자격증에 드는 것만 보인다. 이 화면 자체가 범위 밖이면 이론 줄은 모두 보인다.
   *
   * @param cert    자격증 키
   * @param outside 화면이 고른 자격증의 범위 밖인지
   */
  function filter(cert, outside) {
    document.querySelectorAll("[data-certs]").forEach(function (node) {
      node.hidden = !(outside && node.classList.contains("tile")) && !includes(node.dataset.certs, cert);
    });
    document.querySelectorAll("[data-cert-group]").forEach(function (group) {
      group.hidden = !group.querySelector(".tile:not([hidden])");
    });
    document.querySelectorAll("[data-cert-name]").forEach(function (node) { node.textContent = NAMES[cert]; });
  }

  /**
   * 고른 자격증을 머리말, 안내 글, 화면의 목록에 반영한다.
   *
   * @param cert 자격증 키 (craftsman, industrial, engineer)
   */
  function apply(cert) {
    const pageCerts = document.querySelector("main").dataset.pageCerts;
    const outside = !!pageCerts && !includes(pageCerts, cert);
    const notice = document.querySelector("[data-cert-notice]");

    document.querySelectorAll("[data-cert]").forEach(function (button) {
      button.setAttribute("aria-pressed", String(button.dataset.cert === cert));
    });
    // 소개 · 약관 화면에는 안내 글이 없다
    if (notice) {
      notice.textContent = outside ? NAMES[cert] + " 필기 범위가 아닌 내용이에요." : "";
      notice.hidden = !notice.textContent;
    }
    filter(cert, outside);
    document.dispatchEvent(new CustomEvent("cert:change", { detail: cert }));
  }

  document.addEventListener("DOMContentLoaded", function () {
    const main = document.querySelector("main");
    const own = main.dataset.examCert;
    if (own) {
      main.addEventListener("click", function (event) {
        if (event.target.closest("a")) store.setCert(own);
      });
    }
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
        if (own) location.href = "/exam/" + button.dataset.cert + "/";
        else apply(button.dataset.cert);
      });
    });
    apply(own || store.cert());
  });
})();