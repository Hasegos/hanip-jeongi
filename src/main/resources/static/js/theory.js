/* theory.js — 이론 페이지 */

(function () {
  "use strict";

  const store = window.Hanip.store;
  const api = window.Hanip.api;
  const figure = document.querySelector("[data-figure]");
  const dayButton = document.querySelector("[data-day]");
  const day = dayButton ? Number(dayButton.dataset.day) : 0;

  /**
   * 고른 답을 서버에 남기고, 푼 사람이 충분하면 풀이 현황을 보여 준다.
   *
   * @param question 문제 하나를 담은 요소
   * @param pick     1부터 센 보기 번호
   */
  function sendAnswer(question, pick) {
    api.post("/api/question/" + encodeURIComponent(question.dataset.id) + "/answer", { pick: pick })
      .then(function (result) {
        question.querySelector("[data-solve]").textContent = api.solveText(result);
      })
      .catch(function () {});
  }

  /**
   * 문제 하나에 채점 동작을 붙인다. 처음 고른 답만 채점한다.
   *
   * @param question 문제 하나를 담은 요소
   */
  function setUpQuestion(question) {
    const answer = Number(question.dataset.answer);
    const details = question.querySelector("details");
    const buttons = question.querySelectorAll("[data-pick]");
    details.hidden = true;

    buttons.forEach(function (button, n) {
      button.addEventListener("click", function () {
        if (question.dataset.done) return;
        question.dataset.done = "true";
        store.record(question.dataset.id, n + 1 === answer, question.dataset.subject);
        sendAnswer(question, n + 1);

        buttons[answer - 1].classList.add("choices__item--right");
        buttons[answer - 1].querySelector(".choices__tag").textContent = "정답";
        if (n + 1 !== answer) {
          button.classList.add("choices__item--wrong");
          button.querySelector(".choices__tag").textContent = "내 답";
        }
        details.hidden = false;
        details.open = true;
      });
    });
  }

  /**
   * 문제 카드 하나에서 한 문제씩 보여 준다.
   *
   * @param group 문제 카드
   */
  function setUpGroup(group) {
    const questions = group.querySelectorAll(".question");
    const count = group.querySelector("[data-quiz-count]");
    const next = group.querySelector("[data-next-question]");
    let current = 0;

    /**
     * n번째 문제만 보이고 순번을 고친다.
     *
     * @param n 0부터 센 문제 번호
     */
    function show(n) {
      current = n;
      questions.forEach(function (question, m) { question.hidden = m !== n; });
      count.textContent = (n + 1) + " / " + questions.length;
    }

    questions.forEach(setUpQuestion);
    next.hidden = questions.length < 2;
    next.addEventListener("click", function () { show((current + 1) % questions.length); });
    show(0);
  }

  /**
   * 저장된 완료 여부로 Day 버튼을 고친다.
   */
  function showDay() {
    const done = store.load().done.indexOf(day) >= 0;
    dayButton.setAttribute("aria-pressed", String(done));
    dayButton.textContent = done ? "Day " + day + " 완료함" : "Day " + day + " 완료로 표시";
  }

  /**
   * Day 완료 표시를 켜거나 끈다.
   */
  function toggleDay() {
    const state = store.load();
    const at = state.done.indexOf(day);
    if (at < 0) state.done.push(day);
    else state.done.splice(at, 1);
    store.save(state);
    showDay();
  }

  /**
   * 1000px 아래에서 문제 패널을 아래에서 올라오는 시트로 다룬다.
   * 닫힌 시트는 inert로 막아 키보드가 들어가지 못하게 하고, 열린 시트는 포커스를 안에 가둔다.
   */
  function setUpSheet() {
    const sheet = document.querySelector("[data-sheet]");
    const opener = document.querySelector("[data-sheet-open]");
    const backdrop = document.querySelector("[data-sheet-backdrop]");
    if (!sheet || !opener || !backdrop) return;
    const narrow = window.matchMedia("(max-width: 999px)");
    const closer = sheet.querySelector("[data-sheet-close]");
    const tabs = sheet.querySelectorAll("[data-sheet-tab]");
    let open = false;

    /**
     * 시트 안에서 키보드로 닿을 수 있는 요소를 모은다.
     *
     * @returns 포커스를 받을 수 있는 요소 목록
     */
    function focusable() {
      return Array.prototype.filter.call(
        sheet.querySelectorAll("button, a[href], summary, [tabindex]:not([tabindex='-1'])"),
        function (el) { return el.offsetParent !== null; }
      );
    }

    /**
     * 시트를 열고 닫는다. 넓은 화면에서는 항상 열린 레일이라 아무것도 막지 않는다.
     *
     * @param next 열려면 true
     */
    function setOpen(next) {
      open = next && narrow.matches;
      sheet.classList.toggle("quiz--open", open);
      backdrop.hidden = !open;
      document.body.classList.toggle("sheet-lock", open);
      if (narrow.matches) {
        sheet.inert = !open;
        sheet.setAttribute("role", "dialog");
        sheet.setAttribute("aria-modal", String(open));
      } else {
        sheet.inert = false;
        sheet.removeAttribute("role");
        sheet.removeAttribute("aria-modal");
      }
      if (open) closer.focus();
    }

    /**
     * 시트를 닫고 포커스를 여는 버튼으로 돌려준다.
     */
    function close() {
      if (!open) return;
      setOpen(false);
      opener.focus();
    }

    /**
     * 탭을 고르면 그 종류의 문제 카드만 보인다.
     *
     * @param kind "ox" 또는 "solve"
     */
    function pickTab(kind) {
      sheet.dataset.tab = kind;
      tabs.forEach(function (tab) { tab.setAttribute("aria-selected", String(tab.dataset.sheetTab === kind)); });
    }

    const first = sheet.querySelector("[data-sheet-group]");
    pickTab(first ? first.dataset.sheetGroup : "ox");
    tabs.forEach(function (tab) { tab.addEventListener("click", function () { pickTab(tab.dataset.sheetTab); }); });
    opener.addEventListener("click", function () { setOpen(true); });
    closer.addEventListener("click", close);
    backdrop.addEventListener("click", close);
    sheet.addEventListener("click", function (event) {
      if (event.target.closest("[data-jump]")) close();
    });
    document.addEventListener("keydown", function (event) {
      if (!open) return;
      if (event.key === "Escape") { close(); return; }
      if (event.key !== "Tab") return;
      const items = focusable();
      if (items.length === 0) return;
      const head = items[0];
      const tail = items[items.length - 1];
      if (event.shiftKey && document.activeElement === head) { event.preventDefault(); tail.focus(); }
      else if (!event.shiftKey && document.activeElement === tail) { event.preventDefault(); head.focus(); }
    });
    narrow.addEventListener("change", function () { setOpen(false); });
    setOpen(false);
  }

  document.querySelectorAll("[data-quiz-group]").forEach(setUpGroup);
  setUpSheet();
  document.querySelectorAll("[data-like]").forEach(function (button) { api.bindLike(button); });

  if (figure) {
    document.querySelectorAll("[data-jump]").forEach(function (button) {
      button.addEventListener("click", function () {
        figure.dispatchEvent(new CustomEvent("figure:go", { detail: Number(button.dataset.jump) - 1 }));
        figure.scrollIntoView({ block: "nearest" });
      });
    });
  }

  if (dayButton) {
    dayButton.addEventListener("click", toggleDay);
    showDay();
  }
})();