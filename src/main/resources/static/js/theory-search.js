/* theory-search.js — 이론 목록에서 검색어가 든 카드만 보인다 */

(function () {
  "use strict";

  const input = document.querySelector("[data-search-input]");
  const state = document.querySelector("[data-search-state]");
  const tiles = Array.from(document.querySelectorAll(".tile"), function (node) {
    return { node: node, text: normalize(node.textContent + " " + node.dataset.search) };
  });

  /**
   * 띄어쓰기와 대소문자가 달라도 찾도록 글자를 맞춘다.
   *
   * @param text 원래 글자
   * @returns 공백이 없는 소문자
   */
  function normalize(text) {
    return text.toLowerCase().replace(/\s+/g, "");
  }

  /**
   * 모든 낱말이 든 카드만 남기고 빈 장과 과목을 감춘다. 치는 중인 낱자(ㄱ, ㅏ)는 뺀다.
   */
  function search() {
    const words = input.value.toLowerCase().replace(/[ㄱ-ㅎㅏ-ㅣ]/g, "").split(/\s+/).filter(Boolean);

    tiles.forEach(function (tile) {
      tile.node.classList.toggle("search-miss", !words.every(function (word) { return tile.text.includes(word); }));
    });
    document.querySelectorAll("[data-cert-group]").forEach(function (group) {
      group.classList.toggle("search-miss", !!words.length && !group.querySelector(".tile:not([hidden]):not(.search-miss)"));
    });
    const count = document.querySelectorAll(".tile:not([hidden]):not(.search-miss)").length;
    const cert = document.querySelector('[data-cert][aria-pressed="true"]').textContent.trim();
    state.textContent = !words.length ? ""
      : count ? cert + " 이론 " + count + "개를 찾았어요."
      : cert + " 이론에는 없어요. 다른 낱말이나 다른 자격증으로 찾아보세요.";
  }

  input.addEventListener("input", search);
  document.addEventListener("cert:change", search);
})();