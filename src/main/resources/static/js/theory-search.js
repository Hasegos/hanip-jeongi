/* theory-search.js — 이론 목록에서 검색어가 든 줄만 보인다. 목록에 없으면 본문에서 찾는다 */

(function () {
  "use strict";

  const input = document.querySelector("[data-search-input]");
  const state = document.querySelector("[data-search-state]");
  const tiles = Array.from(document.querySelectorAll(".tile"), function (node) {
    return { node: node, text: normalize(node.textContent + " " + node.dataset.search), body: "" };
  });
  let asked = false;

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
   * 이론 본문을 한 번만 받아 둔다. 받지 못하면 목록에서만 찾는다.
   */
  function loadBodies() {
    if (asked) return;
    asked = true;
    fetch("/api/theory")
      .then(function (response) {
        if (!response.ok) throw new Error(response.status);
        return response.json();
      })
      .then(function (bodies) {
        tiles.forEach(function (tile) { tile.body = normalize(bodies[tile.node.getAttribute("href")] || ""); });
        search();
      })
      .catch(function () { asked = false; });
  }

  /**
   * 모든 낱말이 든 줄만 남기고 보이는 줄을 센다.
   *
   * @param words 찾을 낱말
   * @param field 찾을 곳 (text, body)
   * @returns 고른 자격증에서 남은 줄 수
   */
  function mark(words, field) {
    tiles.forEach(function (tile) {
      tile.node.classList.toggle("search-miss", !words.every(function (word) { return tile[field].includes(word); }));
    });
    return document.querySelectorAll(".tile:not([hidden]):not(.search-miss)").length;
  }

  /**
   * 목록에서 찾고, 없으면 본문에서 찾는다. 빈 장과 과목은 감춘다. 치는 중인 낱자(ㄱ, ㅏ)는 뺀다.
   */
  function search() {
    const words = input.value.toLowerCase().replace(/[ㄱ-ㅎㅏ-ㅣ]/g, "").split(/\s+/).filter(Boolean);

    const listed = mark(words, "text");
    const count = listed || mark(words, "body");
    document.querySelectorAll("[data-cert-group]").forEach(function (group) {
      group.classList.toggle("search-miss", !!words.length && !group.querySelector(".tile:not([hidden]):not(.search-miss)"));
    });
    const cert = document.querySelector('[data-cert][aria-pressed="true"]').textContent.trim();
    state.textContent = !words.length ? ""
      : count && !listed ? cert + " 이론 본문에서 " + count + "개를 찾았어요."
      : count ? cert + " 이론 " + count + "개를 찾았어요."
      : cert + " 이론에는 없어요. 다른 낱말이나 다른 자격증으로 찾아보세요.";
  }

  input.addEventListener("focus", loadBodies);
  input.addEventListener("input", loadBodies);
  input.addEventListener("input", search);
  document.addEventListener("cert:change", search);
})();