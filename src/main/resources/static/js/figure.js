/* figure.js — 단계 그림 재생기 */

(function () {
  "use strict";

  const INTERVAL = 2600;
  const KEY_DELAY = 170;
  const reduced = window.matchMedia("(prefers-reduced-motion: reduce)").matches;

  /**
   * 계산 결과를 화면에 쓸 글자로 바꾼다. 아주 작은 값은 10의 거듭제곱으로 쓴다.
   *
   * @param value 계산 결과
   * @returns 유효숫자 6자리로 다듬은 글자
   */
  function format(value) {
    if (value !== 0 && Math.abs(value) < 0.001) {
      const power = Math.floor(Math.log10(Math.abs(value)));
      const digits = Number((value / Math.pow(10, power)).toPrecision(4));
      const sup = String(power).replace(/-/g, "⁻").replace(/[0-9]/g, function (d) { return "⁰¹²³⁴⁵⁶⁷⁸⁹"[d]; });
      return digits + "×10" + sup;
    }
    return String(Number(value.toPrecision(6)));
  }

  /**
   * 그림 하나에 재생 조작을 붙이고 첫 화면을 그린다.
   *
   * @param root 그림 영역([data-figure] 요소)
   */
  function setUp(root) {
    const list = document.getElementById(root.dataset.figure);
    const toggle = root.querySelector("[data-toggle]");
    const dots = root.querySelector("[data-dots]");
    const keybar = root.querySelector("[data-keybar]");
    const keylist = root.querySelector("[data-keylist]");
    const expr = root.querySelector("[data-calc-expr]");
    const out = root.querySelector("[data-calc-out]");
    let items = [];
    let index = 0;
    let shown = null;
    let chipsShown = [];
    let keysAt = -1;
    let keyTimer = 0;
    let playing = root.hasAttribute("data-autoplay") && !reduced;

    /**
     * 키 순서를 칩으로 깔고 하나씩 눌러 가며 식과 결과를 보여 준다.
     *
     * @param keys 공백으로 나눈 키 순서
     */
    function pressKeys(keys) {
      clearTimeout(keyTimer);
      const chips = window.Hanip.keyChips(keys);
      const nodes = chips.map(function (key) {
        const node = document.createElement("kbd");
        node.textContent = key;
        return node;
      });
      keylist.replaceChildren.apply(keylist, nodes);
      expr.textContent = "";
      out.textContent = "";
      out.classList.remove("calc__out--on");

      const value = window.Hanip.calc(keys);
      let n = 0;

      /**
       * 다음 키 하나를 누른 모양으로 만든다. 끝나면 결과를 띄운다.
       */
      function press() {
        if (n >= nodes.length) {
          if (value !== null) {
            out.textContent = "= " + format(value);
            out.classList.add("calc__out--on");
          }
          return;
        }
        nodes[n].classList.add("kbd--on");
        if (chips[n] !== "=" && chips[n] !== "S⇔D") expr.textContent += (n ? " " : "") + chips[n];
        n++;
        if (reduced) press();
        else keyTimer = setTimeout(press, KEY_DELAY);
      }

      press();
    }

    /**
     * 지금 단계의 그림을 바꾼다. 새로 나온 부분은 강조하고 이어지는 부분은 흐리게 둔다.
     *
     * @param item 지금 단계의 <li>
     */
    function showParts(item) {
      const now = (item.dataset.show || "").split(" ");
      const parts = Array.from(root.querySelectorAll("[data-show]"));
      const fresh = parts.filter(function (part) {
        return shown && now.indexOf(part.dataset.show) >= 0 && shown.indexOf(part.dataset.show) < 0;
      });
      parts.forEach(function (part) {
        const on = now.indexOf(part.dataset.show) >= 0;
        const base = !!part.querySelector(".fig__floor");
        part.classList.toggle("fig__off", !on);
        part.classList.toggle("fig__new", fresh.indexOf(part) >= 0);
        part.classList.toggle("fig__old", on && !base && fresh.length > 0 && fresh.indexOf(part) < 0);
      });
      shown = now;
    }

    /**
     * 지금 단계의 값 칩을 그림 위에 깐다. 앞 단계에 없던 칩은 강조한다.
     *
     * @param item 지금 단계의 <li>
     */
    function showChips(item) {
      const box = root.querySelector("[data-chips]");
      if (!box) return;
      const now = (item.dataset.chips || "").split("|").filter(Boolean);
      const nodes = now.map(function (text) {
        const node = document.createElement("li");
        const fresh = chipsShown.length > 0 && chipsShown.indexOf(text) < 0;
        node.className = "chips__item" + (fresh ? " chips__item--new" : "");
        node.textContent = text;
        return node;
      });
      box.replaceChildren.apply(box, nodes);
      box.hidden = nodes.length === 0;
      chipsShown = now;
    }

    /**
     * 지금 단계의 값을 그림 · 제목 · 단계 점 · 키에 반영한다.
     */
    function render() {
      if (!items.length) return;
      const item = items[index];
      root.querySelectorAll("[data-bind]").forEach(function (label) {
        label.textContent = item.dataset[label.dataset.bind] || "";
      });
      showParts(item);
      showChips(item);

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
      Array.from(dots.children).forEach(function (dot, n) {
        dot.classList.toggle("dots__item--on", n === index);
        dot.classList.toggle("dots__item--done", n < index);
        dot.firstElementChild.setAttribute("aria-current", n === index ? "step" : "false");
      });
      items.forEach(function (other, n) {
        const button = other.querySelector("button");
        if (button) button.classList.toggle("steps__button--on", n === index);
      });

      keybar.classList.toggle("calc--hidden", !item.dataset.keys);
      if (item.dataset.keys && keysAt !== index) pressKeys(item.dataset.keys);
      if (!item.dataset.keys) clearTimeout(keyTimer);
      keysAt = item.dataset.keys ? index : -1;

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
     * 단계 목록을 읽어 이름 점을 만들고 첫 화면을 그린다.
     *
     * @param start 처음 보일 0부터 센 단계 번호
     */
    function load(start) {
      items = Array.from(list.querySelectorAll("li"));
      dots.replaceChildren();
      items.forEach(function (item, n) {
        const dot = document.createElement("li");
        dot.className = "dots__item";
        const button = document.createElement("button");
        button.type = "button";
        button.className = "dots__button";
        const num = document.createElement("span");
        num.className = "dots__num";
        num.textContent = n + 1;
        const name = document.createElement("span");
        name.className = "dots__name";
        name.textContent = item.querySelector("strong").textContent;
        button.append(num, name);
        button.addEventListener("click", function () { go(n); });
        dot.appendChild(button);
        dots.appendChild(dot);
        const jump = item.querySelector("button");
        if (jump) jump.addEventListener("click", function () { go(n); });
      });

      shown = null;
      keysAt = -1;
      index = Math.max(0, Math.min(items.length - 1, start));
      render();
    }

    /**
     * 첫 단계부터 다시 재생한다.
     */
    function replay() {
      index = 0;
      playing = !reduced;
      shown = null;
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
      const visible = Math.min(box.bottom, window.innerHeight) - Math.max(box.top, 0);
      return box.height > 0 && visible >= Math.min(box.height, window.innerHeight) / 2;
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

    load(0);
  }

  document.addEventListener("DOMContentLoaded", function () {
    document.querySelectorAll("[data-figure]").forEach(setUp);
  });
})();