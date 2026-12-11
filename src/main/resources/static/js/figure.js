/* =============================
  figure.js — 단계 그림 재생기
  - [data-figure="<단계 목록 id>"] 안의 그림을 목록의 data-* 값으로 바꾼다.
    data-note 칸이 있으면 그 단계의 설명 글을 보여 준다.
    data-bind 는 글자, data-show 는 보일 부분, data-flux 는 강조선의 진하기다.
  - 단축키: ← → 단계 이동, Space 재생 · 멈춤, R 처음 단계.
  - 키 칸은 숨겨도 높이가 같도록 계산 단계의 키를 미리 넣어 둔다.
  - 화면 스크립트가 figure:step 을 들을 수 있게 문서를 다 읽은 뒤 시작한다.
  - 받는 이벤트: figure:go(detail = 0부터 센 단계), figure:replay,
    figure:load(detail = 목록을 다시 읽고 시작할 단계). 보내는 이벤트: figure:step.
  ============================= */

(function () {
  "use strict";

  const INTERVAL = 2600;
  const reduced = window.matchMedia("(prefers-reduced-motion: reduce)").matches;

  /**
   * 그림 하나에 재생 조작을 붙이고 첫 화면을 그린다.
   *
   * @param root 그림 영역([data-figure] 요소)
   */
  function setUp(root) {
    const list = document.getElementById(root.dataset.figure);
    const toggle = root.querySelector("[data-toggle]");
    const segbar = root.querySelector(".segbar");
    const keybar = root.querySelector("[data-keybar]");
    const keylist = root.querySelector("[data-keylist]");
    let items = [];
    let index = 0;
    let playing = root.hasAttribute("data-autoplay") && !reduced;

    /**
     * 공백으로 나눈 키 순서를 <kbd> 로 바꿔 넣는다.
     *
     * @param keys 공백으로 나눈 키 순서
     */
    function setKeys(keys) {
      const nodes = keys.split(" ").map(function (key) {
        const node = document.createElement("kbd");
        node.textContent = key;
        return node;
      });
      keylist.replaceChildren.apply(keylist, nodes);
    }

    /**
     * 지금 단계의 값을 그림 · 제목 · 진행 막대 · 키에 반영한다.
     */
    function render() {
      if (!items.length) return;
      const item = items[index];
      root.querySelectorAll("[data-bind]").forEach(function (label) {
        label.textContent = item.dataset[label.dataset.bind] || "";
      });
      const shown = (item.dataset.show || "").split(" ");
      root.querySelectorAll("[data-show]").forEach(function (part) {
        part.classList.toggle("fig__off", shown.indexOf(part.dataset.show) < 0);
      });

      const flux = root.querySelector("[data-flux]");
      if (flux) {
        const level = Number(item.dataset.flux);
        flux.setAttribute("opacity", level);
        flux.classList.toggle("fig__flux--running", playing && level === 1);
      }

      root.querySelector("[data-title]").textContent = item.querySelector("strong").textContent;
      const note = root.querySelector("[data-note]");
      const body = item.querySelector(".steps__body");
      if (note) note.textContent = body ? body.textContent : "";
      root.querySelector("[data-count]").textContent = (index + 1) + " / " + items.length;
      Array.from(segbar.children).forEach(function (bar, n) {
        bar.classList.toggle("segbar__item--on", n <= index);
      });
      items.forEach(function (other, n) {
        const button = other.querySelector("button");
        if (button) button.classList.toggle("steps__button--on", n === index);
      });

      if (item.dataset.keys) setKeys(item.dataset.keys);
      keybar.classList.toggle("keybar--hidden", !item.dataset.keys);

      toggle.classList.toggle("btn--playing", playing);
      toggle.setAttribute("aria-label", playing ? "일시정지" : "자동 재생");

      const detail = { last: index === items.length - 1 };
      root.dispatchEvent(new CustomEvent("figure:step", { detail: detail }));
    }

    /**
     * 지정한 단계로 가고 자동 재생을 멈춘다.
     *
     * @param next 0부터 센 단계 번호. 범위를 벗어나면 끝 단계로 맞춘다
     */
    function go(next) {
      index = Math.max(0, Math.min(items.length - 1, next));
      playing = false;
      render();
    }

    /**
     * 단계 목록을 읽어 진행 막대와 키 칸을 만들고 첫 화면을 그린다.
     *
     * @param start 처음 보일 0부터 센 단계 번호
     */
    function load(start) {
      items = Array.from(list.querySelectorAll("li"));
      segbar.replaceChildren();
      items.forEach(function (item, n) {
        const bar = document.createElement("i");
        bar.className = "segbar__item";
        segbar.appendChild(bar);
        const button = item.querySelector("button");
        if (button) button.addEventListener("click", function () { go(n); });
      });

      const firstKeys = items.find(function (item) { return item.dataset.keys; });
      if (firstKeys) setKeys(firstKeys.dataset.keys);
      keybar.hidden = !firstKeys;
      index = Math.max(0, Math.min(items.length - 1, start));
      render();
    }

    /**
     * 첫 단계부터 다시 재생한다.
     */
    function replay() {
      index = 0;
      playing = !reduced;
      render();
    }

    root.querySelector("[data-prev]").addEventListener("click", function () { go(index - 1); });
    root.querySelector("[data-next]").addEventListener("click", function () { go(index + 1); });
    toggle.addEventListener("click", function () {
      playing = !playing;
      render();
    });
    root.addEventListener("figure:go", function (event) { go(event.detail); });
    root.addEventListener("figure:replay", replay);
    root.addEventListener("figure:load", function (event) {
      playing = false;
      load(event.detail);
    });

    /**
     * 그림이 단축키를 받을 만큼 화면에 보이는지 알려 준다.
     *
     * @returns 그림(화면보다 크면 화면)의 절반 이상이 보이면 true
     */
    function inView() {
      const box = root.getBoundingClientRect();
      const shown = Math.min(box.bottom, window.innerHeight) - Math.max(box.top, 0);
      return box.height > 0 && shown >= Math.min(box.height, window.innerHeight) / 2;
    }

    /**
     * 마우스로 누른 버튼은 포커스를 놓아 Space 가 다시 재생 · 멈춤으로 가게 한다.
     *
     * @param event 그림 또는 단계 목록의 click 이벤트
     */
    function release(event) {
      const button = event.target.closest("button");
      if (button && event.detail) button.blur();
    }

    root.addEventListener("click", release);
    list.addEventListener("click", release);

    document.addEventListener("keydown", function (event) {
      if (event.ctrlKey || event.metaKey || event.altKey || event.shiftKey) return;
      if (event.target.closest("input, textarea, select")) return;
      if (event.key === "ArrowLeft") go(index - 1);
      if (event.key === "ArrowRight") go(index + 1);
      if (event.code === "KeyR" && inView()) go(0);
      if (event.code === "Space" && !event.repeat && !event.target.closest("button, summary, a") && inView()) {
        event.preventDefault();
        playing = !playing;
        render();
      }
    });

    setInterval(function () {
      if (!playing || !items.length) return;
      index = (index + 1) % items.length;
      render();
    }, INTERVAL);

    load(Number(root.dataset.start || 0));
  }

  document.addEventListener("DOMContentLoaded", function () {
    document.querySelectorAll("[data-figure]").forEach(setUp);
  });
})();