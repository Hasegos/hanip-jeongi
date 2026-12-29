/* quiz.js — 문제풀이: 과목별 CBT, 랜덤 퀴즈, 틀린 문제 */

(function () {
  "use strict";

  const store = window.Hanip.store;
  const api = window.Hanip.api;
  const MARKS = "①②③④";

  /**
   * 화면에서 요소 하나를 찾는다.
   *
   * @param selector CSS 선택자
   * @returns 찾은 요소
   */
  function find(selector) {
    return document.querySelector(selector);
  }

  const page = find("[data-email]");
  const home = find("[data-home]");
  const view = find("[data-solve-view]");
  const figure = find("[data-figure]");
  const steps = document.getElementById("quiz-steps");
  const likeButton = find("[data-like]");
  const nextButtons = document.querySelectorAll("[data-next-question]");
  const subjectRows = Array.from(document.querySelectorAll("[data-subject]"));
  const CRAFTSMAN_GROUPS = { circuits: "electromagnetics", power: "installation", regulations: "installation" };
  const MAX_HARD = 20;
  const subjectNames = {};

  let items = [];
  let mockItems = [];
  let rates = {};
  const loadedMocks = [];
  let cert = store.cert();
  let mode = "";
  let subject = "";
  let cbt = "";
  let list = [];
  let index = 0;
  let session = { played: 0, right: 0, streak: 0 };

  /**
   * 태그, 클래스, 글자를 가진 요소를 만든다.
   *
   * @param tag       태그 이름
   * @param className 클래스. 없으면 빈 글자
   * @param text      글자. 없으면 빈 글자
   * @returns 만든 요소
   */
  function make(tag, className, text) {
    const node = document.createElement(tag);
    node.className = className;
    node.textContent = text;
    return node;
  }

  /**
   * 고른 자격증에 해당하는 문제를 돌려준다.
   *
   * @returns 문제 목록
   */
  function available() {
    const cert = store.cert();
    return items.filter(function (item) { return item.question.certs.indexOf(cert) >= 0; });
  }

  /**
   * 틀린 문제 목록에 오른 문제를 돌려준다. 모의고사에서 틀린 문제도 든다.
   *
   * @returns 문제 목록
   */
  function wrongItems() {
    const ids = store.load().wrong;
    const cert = store.cert();
    return items.concat(mockItems).filter(function (item) {
      return item.question.certs.indexOf(cert) >= 0 && ids.indexOf(item.question.id) >= 0;
    });
  }

  /**
   * 고른 자격증에서 전체 정답률이 낮은 문제를 20개까지 돌려준다. 모두 맞힌 문제는 뺀다.
   *
   * @returns 정답률이 낮은 순의 문제 목록
   */
  function hardItems() {
    const rate = function (item) { return rates[item.question.id].rate; };
    return available()
      .filter(function (item) { return rates[item.question.id] && rate(item) < 100; })
      .sort(function (a, b) { return rate(a) - rate(b); })
      .slice(0, MAX_HARD);
  }

  /**
   * 많이 틀리는 문제 줄을 고친다. 정답률이 모인 문제가 없으면 누를 수 없다.
   */
  function showHard() {
    const count = hardItems().length;
    find('[data-start="hard"]').disabled = !count;
    find("[data-hard-state]").textContent = count ? "다른 사람들이 많이 틀린 문제예요" : "푼 사람이 모이면 열려요";
    find("[data-hard-count]").textContent = count ? count + "문항" : "";
  }

  /**
   * 틀린 문제에 든 모의고사 문제를 서버에서 받아 둔다. 받지 못한 회차는 건너뛴다.
   *
   * @returns 다 받으면 끝나는 Promise
   */
  function loadMocks() {
    const numbers = [];
    store.load().wrong.forEach(function (id) {
      const found = /^mk(\d+)-/.exec(id);
      if (found && loadedMocks.indexOf(found[1]) < 0) {
        loadedMocks.push(found[1]);
        numbers.push(found[1]);
      }
    });
    return Promise.all(numbers.map(function (n) {
      return fetch("/api/mock/" + n)
        .then(function (response) { return response.ok ? response.json() : null; })
        .catch(function () { return null; });
    })).then(function (mocks) {
      mocks.filter(Boolean).forEach(function (mock) {
        mock.sections.forEach(function (section) {
          section.questions.forEach(function (question) {
            const topic = question.concept.indexOf("/") < 0 ? [section.subject, question.concept] : question.concept.split("/");
            mockItems.push({ subject: topic[0], concept: topic[1], question: question, like: null, mock: true });
          });
        });
      });
    });
  }

  /**
   * 문제를 묶을 과목을 돌려준다. 기능사는 시험처럼 전기이론, 전기기기, 전기설비로 묶는다.
   *
   * @param key 과목 주소
   * @returns 묶음을 대표하는 과목 주소
   */
  function groupOf(key) {
    return store.cert() === "craftsman" && CRAFTSMAN_GROUPS[key] || key;
  }

  /**
   * 과목 묶음의 이름을 돌려준다.
   *
   * @param key 묶음을 대표하는 과목 주소
   * @returns 과목 이름
   */
  function subjectName(key) {
    return store.cert() === "craftsman" && key === "electromagnetics" ? "전기이론" : subjectNames[key];
  }

  /**
   * 과목 묶음의 푼 수와 맞힌 수를 더한다.
   *
   * @param subjects 과목별 기록
   * @param key      묶음을 대표하는 과목 주소
   * @returns { solved, correct }
   */
  function recordOf(subjects, key) {
    return Object.keys(subjects).reduce(function (sum, name) {
      if (groupOf(name) !== key) return sum;
      return { solved: sum.solved + subjects[name].solved, correct: sum.correct + subjects[name].correct };
    }, { solved: 0, correct: 0 });
  }

  /**
   * 과목별 CBT 답안을 두는 키를 돌려준다.
   *
   * @param key 묶음을 대표하는 과목 주소
   * @returns localStorage 키
   */
  function sheetKey(key) {
    return "hanip.cbt." + store.cert() + "." + key;
  }

  /**
   * 과목별 CBT 의 답안을 저장한다. 다른 방법으로 풀 때는 저장하지 않는다.
   */
  function saveSheet() {
    if (mode !== "cbt") return;
    const picks = {};
    list.forEach(function (row) { if (row.pick) picks[row.item.question.id] = row.pick; });
    store.writePicks(sheetKey(cbt), picks);
  }

  /**
   * 푸는 방법 고르기 화면을 보여 준다.
   */
  function showHome() {
    const questions = available();
    const state = store.load();
    const wrong = wrongItems();

    subjectRows.forEach(function (row) {
      const key = row.dataset.subject;
      const own = questions.filter(function (item) { return groupOf(item.subject) === key; });
      const count = own.length;
      const picks = store.readPicks(sheetKey(key)) || {};
      const answered = own.filter(function (item) { return picks[item.question.id]; }).length;
      const record = recordOf(state.subjects, key);
      const rate = record.solved ? Math.round(record.correct / record.solved * 100) : null;
      const merged = store.cert() === "engineer" && (key === "circuits" || key === "control");
      const risk = store.enough(record.solved) && rate < 40 && store.cert() !== "craftsman" && !merged;

      row.hidden = !count;
      row.querySelector("strong").textContent = subjectName(key);
      row.querySelector("[data-subject-state]").textContent = count + "문항"
        + (answered ? ", 답안지에 " + answered + "문항 답함" : "");
      row.querySelector("[data-subject-rate]").textContent =
        !count || rate === null ? "" : record.solved + "문항 풀이 · 정답률 " + rate + "%" + (risk ? ", 과락 위험" : "");
    });

    find("[data-wrong-count]").textContent = wrong.length + "문항";
    find('[data-start="wrong"]').disabled = !wrong.length;
    find('[data-start="random"]').disabled = !questions.length;
    showHard();
    view.hidden = true;
    home.hidden = false;
  }

  /**
   * 문제 하나를 풀이 목록의 줄로 만든다.
   *
   * @param item 문제
   * @returns 고른 답, 다시 풀기 여부, 풀이 현황을 담은 줄
   */
  function entry(item) {
    return { item: item, pick: 0, retried: false, solve: "" };
  }

  /**
   * 랜덤 퀴즈의 다음 문제를 고른다. 낼 문제가 한 바퀴 다 나올 때까지 겹치지 않고, 새 바퀴에서도 바로 앞 문제는 피한다.
   *
   * @returns 풀이 목록의 줄. 낼 문제가 없으면 null
   */
  function randomEntry() {
    const pool = available().filter(function (item) { return !subject || groupOf(item.subject) === subject; });
    const used = list.slice(-(list.length % pool.length || 1)).map(function (row) { return row.item; });
    const fresh = pool.length > 1 ? pool.filter(function (item) { return used.indexOf(item) < 0; }) : pool;
    return fresh.length ? entry(fresh[Math.floor(Math.random() * fresh.length)]) : null;
  }

  /**
   * 랜덤 퀴즈의 과목 선택 버튼을 만든다.
   */
  function showFilter() {
    const keys = [""].concat(subjectRows
      .map(function (row) { return row.dataset.subject; })
      .filter(function (key) {
        return available().some(function (item) { return groupOf(item.subject) === key; });
      }));
    const buttons = keys.map(function (key) {
      const button = make("button", "btn", key ? subjectName(key) : "전체");
      button.type = "button";
      button.setAttribute("aria-pressed", String(key === subject));
      button.addEventListener("click", function () {
        subject = key;
        list = [];
        list = [randomEntry()];
        index = 0;
        showFilter();
        render();
      });
      return button;
    });
    const filter = find("[data-filter]");
    filter.replaceChildren.apply(filter, buttons);
    buttons[keys.indexOf(subject)].scrollIntoView({ block: "nearest", inline: "center" });
  }

  /**
   * 고른 방법으로 풀이를 시작한다.
   *
   * @param next 방법 (cbt, random, wrong, hard)
   * @param key  CBT 의 과목 주소. 다른 방법이면 빈 글자
   */
  function start(next, key) {
    mode = next;
    cbt = key;
    subject = "";
    session = { played: 0, right: 0, streak: 0 };
    index = 0;
    list = [];

    if (mode === "random") {
      list = [randomEntry()];
      showFilter();
    } else {
      list = (mode === "cbt"
        ? available().filter(function (item) { return groupOf(item.subject) === key; })
        : mode === "hard" ? hardItems() : wrongItems()).map(entry);
    }
    if (mode === "cbt") {
      const picks = store.readPicks(sheetKey(key)) || {};
      list.forEach(function (row) { row.pick = picks[row.item.question.id] || 0; });
      index = Math.max(0, list.findIndex(function (row) { return !row.pick; }));
    }

    find("[data-solve-title]").textContent =
      mode === "cbt" ? subjectName(key) + " CBT" : mode === "wrong" ? "틀린 문제" : mode === "hard" ? "많이 틀리는 문제" : "랜덤 퀴즈";
    find("[data-solve-count]").textContent = mode === "random" ? "" : list.length + "문항";
    find("[data-random]").hidden = mode !== "random";
    find("[data-sheet]").hidden = mode === "random";
    find(".split").classList.toggle("split--single", mode === "random");
    find("[data-result]").textContent = "";
    home.hidden = true;
    view.hidden = false;
    render();
    window.scrollTo(0, 0);
  }

  /**
   * 지금 문제의 보기를 만든다. 답을 골랐으면 정답과 내 답을 표시한다.
   *
   * @param row 풀이 목록의 줄
   */
  function showChoices(row) {
    const question = row.item.question;
    const ox = question.type === "ox";
    const nodes = question.choices.map(function (choice, n) {
      const button = make("button", "choices__item", "");
      const right = row.pick && n + 1 === question.answer;
      const wrong = row.pick === n + 1 && !right;
      button.type = "button";
      if (!ox) button.appendChild(make("span", "choices__number", MARKS[n]));
      button.appendChild(make("span", "", choice));
      button.appendChild(make("span", "choices__tag", right ? "정답" : wrong ? "내 답" : ""));
      if (right) button.classList.add("choices__item--right");
      if (wrong) button.classList.add("choices__item--wrong");
      button.addEventListener("click", function () { pick(n + 1); });
      return button;
    });
    const choices = find("[data-choices]");
    choices.classList.toggle("choices--ox", ox);
    window.Hanip.swapButtons(choices, nodes);
  }

  /**
   * 문제 전용 풀이 단계를 단계 목록의 줄로 만든다.
   *
   * @param step 단계 값
   * @param n    0부터 센 순번
   * @returns 만든 줄
   */
  function stepItem(step, n) {
    const item = document.createElement("li");
    const button = make("button", "steps__button", "");
    const body = document.createElement("span");
    ["v1", "v2", "flux", "n1", "n2", "keys"].forEach(function (name) {
      item.dataset[name] = step[name];
    });
    if (Number(step.flux) > 0) item.dataset.show = "flux";
    button.type = "button";
    body.appendChild(make("strong", "steps__title", step.title));
    body.appendChild(make("span", "sub steps__body", step.body));
    button.appendChild(make("span", "meta", String(n + 1)));
    button.appendChild(body);
    item.appendChild(button);
    return item;
  }

  /**
   * 지금 문제의 풀이 단계를 그림에 싣는다. 단계가 없는 개념이면 그림을 숨긴다.
   *
   * @param item 문제
   */
  function showFigure(item) {
    const question = item.question;
    const key = item.subject + "/" + item.concept;
    const source = find('[data-steps="' + key + '"]');
    const view = find('[data-view="' + key + '"]');
    const nodes = question.steps.length
      ? question.steps.map(stepItem)
      : source ? Array.from(source.content.cloneNode(true).querySelectorAll("li")) : [];
    const first = question.steps.length || !question.vizStep ? 0 : question.vizStep - 1;

    steps.replaceChildren.apply(steps, nodes);
    figure.hidden = !nodes.length || !view;
    if (view) figure.querySelector(".fig__view").replaceWith(view.content.cloneNode(true));
    figure.dispatchEvent(new CustomEvent("figure:load", { detail: first }));
  }

  /**
   * 지금 문제의 풀이, 근거, 계산기 키, 그림, 추천을 보여 준다.
   *
   * @param item 문제
   */
  function showExplain(item) {
    const question = item.question;
    const step = question.steps.find(function (other) { return other.keys; });
    const sequence = question.keys || (step ? step.keys : "");
    const keyBox = find("[data-keys]");
    const theory = find("[data-theory]");
    const source = find("[data-source]");

    find("[data-answer-text]").textContent = "정답 " + question.choices[question.answer - 1];
    find("[data-explanation]").textContent = question.explanation;
    source.textContent = question.source ? "근거 · " + question.source : "";
    source.hidden = !question.source;
    window.Hanip.keyLine(keyBox, sequence);
    theory.href = "/" + item.subject + "/" + item.concept + "/";
    likeButton.hidden = !item.like;
    if (item.like) {
      likeButton.dataset.like = "/api/question/" + encodeURIComponent(question.id) + "/like";
      api.showLike(likeButton, item.like);
    }
    find("[data-like-message]").textContent = "";
    showFigure(item);
  }

  /**
   * 답안지의 번호판과 푼 수를 고친다.
   */
  function showSheet() {
    const buttons = list.map(function (row, n) {
      const button = make("button", "sheet__number", String(n + 1));
      button.type = "button";
      if (row.pick) {
        button.classList.add(row.pick === row.item.question.answer
          ? "sheet__number--done" : "sheet__number--miss");
      }
      if (n === index) button.classList.add("sheet__number--now");
      button.setAttribute("aria-label", (n + 1) + "번 "
        + (row.pick ? row.pick === row.item.question.answer ? "맞힘" : "틀림" : "미응답"));
      button.setAttribute("aria-current", String(n === index));
      button.addEventListener("click", function () { go(n); });
      return button;
    });
    const solved = list.filter(function (row) { return row.pick; }).length;
    window.Hanip.swapButtons(find("[data-omr]"), buttons);
    find("[data-solved-count]").textContent = solved + " / " + list.length;
    find("[data-restart]").disabled = !solved;
  }

  /**
   * 랜덤 퀴즈의 푼 문항, 정답률, 연속 정답을 고친다.
   */
  function showSession() {
    const rate = session.played ? Math.round(session.right / session.played * 100) + "%" : "-";
    find("[data-random-stat]").textContent =
      "푼 문항 " + session.played + ", 정답률 " + rate + ", 연속 정답 " + session.streak;
  }

  /**
   * 지금 문제를 화면에 그린다.
   */
  function render() {
    const row = list[index];
    const question = row.item.question;

    find("[data-number]").textContent = (index + 1) + "번";
    find("[data-question]").textContent = question.question;
    find("[data-report]").textContent = question.id;
    find("[data-retry]").disabled = !row.pick;
    find("[data-prev-question]").disabled = index === 0;
    nextButtons.forEach(function (button) { button.disabled = mode !== "random" && index === list.length - 1; });
    find("[data-solve]").textContent = row.solve;
    find("[data-explain]").hidden = !row.pick;
    showChoices(row);
    if (row.pick) showExplain(row.item);
    if (mode === "random") showSession();
    else showSheet();
  }

  /**
   * 문제를 옮기고, 문제가 화면 위로 벗어나 있으면 그 자리로 올린다.
   *
   * @param n 0부터 센 문제 번호
   */
  function go(n) {
    index = n;
    render();
    window.Hanip.showTop(find(".solve__head"));
  }

  /**
   * 답을 고른다. 처음 고른 답만 채점해 기록하고 서버에 보낸다.
   *
   * @param number 1부터 센 보기 번호
   */
  function pick(number) {
    const row = list[index];
    const question = row.item.question;
    if (row.pick) return;
    row.pick = number;
    saveSheet();
    find("[data-result]").textContent = "";

    if (!row.retried) {
      const ok = number === question.answer;
      store.record(question.id, ok, row.item.subject);
      session.played += 1;
      session.right += ok ? 1 : 0;
      session.streak = ok ? session.streak + 1 : 0;
      if (!row.item.mock) {
        api.post("/api/question/" + encodeURIComponent(question.id) + "/answer", { pick: number })
          .then(function (result) {
            row.solve = api.solveText(result);
            if (list[index] === row) find("[data-solve]").textContent = row.solve;
          })
          .catch(function () {});
      }
    }
    render();
  }

  /**
   * 다음 문제로 간다. 랜덤 퀴즈는 끝에서 새 문제를 더한다.
   */
  function next() {
    if (index === list.length - 1) {
      const row = mode === "random" ? randomEntry() : null;
      if (!row) return;
      list.push(row);
    }
    go(index + 1);
  }

  /**
   * 주소의 #wrong, #cbt-과목 이 가리키는 문제를 바로 연다. 풀 문제가 없으면 고르기 화면에 둔다.
   */
  function openHash() {
    const key = location.hash.slice(1);
    const button = key === "wrong" ? find('[data-start="wrong"]')
      : subjectRows.find(function (row) { return "cbt-" + row.dataset.subject === key.replace(/[a-z]+$/, groupOf); });
    if (button && !button.disabled && !button.hidden) button.click();
  }

  subjectRows.forEach(function (row) {
    subjectNames[row.dataset.subject] = row.querySelector("strong").textContent;
    row.addEventListener("click", function () { start("cbt", row.dataset.subject); });
  });
  find('[data-start="random"]').addEventListener("click", function () { start("random", ""); });
  find('[data-start="wrong"]').addEventListener("click", function () { start("wrong", ""); });
  find('[data-start="hard"]').addEventListener("click", function () { start("hard", ""); });
  find("[data-exit]").addEventListener("click", showHome);
  nextButtons.forEach(function (button) { button.addEventListener("click", next); });
  find("[data-explain] [data-next-question]").addEventListener("click", function () {
    find("[data-question]").focus({ preventScroll: true });
  });
  find("[data-prev-question]").addEventListener("click", function () { go(index - 1); });
  find("[data-retry]").addEventListener("click", function () {
    list[index].pick = 0;
    list[index].retried = true;
    saveSheet();
    find("[data-result]").textContent = "";
    render();
  });
  find("[data-submit]").addEventListener("click", function () {
    const solved = list.filter(function (row) { return row.pick; });
    const right = solved.filter(function (row) { return row.pick === row.item.question.answer; });
    find("[data-result]").textContent = "맞힘 " + right.length + ", 틀림 " +
      (solved.length - right.length) + ", 미응답 " + (list.length - solved.length);
  });
  find("[data-restart]").addEventListener("click", function () {
    const solved = list.filter(function (row) { return row.pick; }).length;
    find("[data-reset-text]").textContent = "답안지에서 답한 " + solved + "문항을 지우고 1번부터 풀어요. 정답률과 틀린 문제 기록은 그대로 남아요.";
    find("[data-reset]").showModal();
  });
  find("[data-reset-cancel]").addEventListener("click", function () { find("[data-reset]").close(); });
  find("[data-reset-ok]").addEventListener("click", function () {
    find("[data-reset]").close();
    list = list.map(function (row) { return entry(row.item); });
    saveSheet();
    index = 0;
    find("[data-result]").textContent = "";
    render();
    window.scrollTo(0, 0);
  });
  api.bindLike(likeButton, function (url, like) {
    const item = items.find(function (other) {
      return url === "/api/question/" + encodeURIComponent(other.question.id) + "/like";
    });
    item.like = like;
  });
  document.addEventListener("cert:change", function (event) {
    const changed = event.detail !== cert;
    cert = event.detail;
    if (changed && items.length) loadMocks().then(showHome);
  });

  fetch("/api/quiz")
    .then(function (response) {
      if (!response.ok) throw new Error(response.status);
      return response.json();
    })
    .then(function (data) {
      items = data;
      return loadMocks();
    })
    .then(function () {
      find("[data-load-message]").hidden = true;
      showHome();
      openHash();
      return fetch("/api/rates/questions")
        .then(function (response) { return response.ok ? response.json() : {}; })
        .catch(function () { return {}; });
    })
    .then(function (data) {
      rates = data;
      showHard();
    })
    .catch(function () {
      find("[data-load-message]").textContent = "지금은 문제를 불러올 수 없어요. 잠시 후 다시 열어 주세요.";
    });
})();