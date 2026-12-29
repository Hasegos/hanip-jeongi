/* mock.js — 모의고사: 시작, 풀이, 채점, 결과 */

(function () {
  "use strict";

  const store = window.Hanip.store;
  const MARKS = "①②③④";
  const PASS_AVERAGE = 60;

  /**
   * 화면에서 요소 하나를 찾는다.
   *
   * @param selector CSS 선택자
   * @returns 찾은 요소
   */
  function find(selector) {
    return document.querySelector(selector);
  }

  const page = find("main");
  const n = Number(page.dataset.n);
  const PASS_EACH = page.dataset.certKey === "craftsman" ? 0 : 40;
  const limit = Number(page.dataset.minutes) * 60 * 1000;
  const RUN_KEY = "hanip.mock." + n;
  const LAST_KEY = RUN_KEY + ".last";
  const views = { intro: find("[data-intro]"), exam: find("[data-exam]"), result: find("[data-result]") };

  let rows = [];
  let run = null;
  let timer = 0;
  let result = null;
  let reviewAll = false;
  let reviewQuery = "";
  let reviewSubject = "";
  let reviewPage = 0;
  const PAGE_SIZE = 10;
  let omrButtons = [];
  let tabButtons = [];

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
   * 세 화면 중 하나만 보인다.
   *
   * @param name intro, exam, result 중 하나
   */
  function show(name) {
    Object.keys(views).forEach(function (key) { views[key].hidden = key !== name; });
    window.scrollTo(0, 0);
  }

  /**
   * 과목 이름을 시작 화면의 줄에서 읽는다.
   *
   * @param key 과목 주소
   * @returns 과목 이름
   */
  function subjectName(key) {
    return find('[data-intro] [data-subject="' + key + '"] strong').textContent;
  }

  /**
   * 풀이 상태를 저장한다.
   */
  function saveRun() {
    try {
      localStorage.setItem(RUN_KEY, JSON.stringify(run));
    } catch (e) {
    }
  }

  /**
   * 저장된 풀이 상태를 읽고 형식이 틀린 값은 버린다.
   *
   * @returns 풀이 상태. 없거나 틀리면 null
   */
  function readRun() {
    let saved;
    try {
      saved = JSON.parse(localStorage.getItem(RUN_KEY));
    } catch (e) {
      return null;
    }
    if (!saved || !Number.isInteger(saved.startedAt) || !Number.isInteger(saved.index)) return null;
    const ids = {};
    rows.forEach(function (row) { ids[row.question.id] = true; });
    const next = { startedAt: saved.startedAt, index: Math.min(Math.max(saved.index, 0), rows.length - 1), answers: {}, flags: {} };
    Object.keys(saved.answers || {}).forEach(function (id) {
      const pick = saved.answers[id];
      if (ids[id] && Number.isInteger(pick) && pick >= 1 && pick <= 4) next.answers[id] = pick;
    });
    Object.keys(saved.flags || {}).forEach(function (id) {
      if (ids[id] && saved.flags[id] === true) next.flags[id] = true;
    });
    return next;
  }

  /**
   * 저장된 풀이 상태를 지운다.
   */
  function clearRun() {
    try {
      localStorage.removeItem(RUN_KEY);
    } catch (e) {
    }
  }

  /**
   * 남은 시간을 돌려준다.
   *
   * @returns 남은 시간(ms)
   */
  function remaining() {
    return limit - (Date.now() - run.startedAt);
  }

  /**
   * 시간(ms)을 시:분:초 글자로 만든다.
   *
   * @param ms 시간
   * @returns 글자
   */
  function clock(ms) {
    const total = Math.max(0, Math.ceil(ms / 1000));
    const pad = function (value) { return String(value).padStart(2, "0"); };
    return Math.floor(total / 3600) + ":" + pad(Math.floor(total / 60) % 60) + ":" + pad(total % 60);
  }

  /**
   * 남은 시간을 고치고, 다 되면 자동으로 제출한다.
   */
  function tick() {
    const left = remaining();
    const node = find("[data-timer]");
    node.textContent = clock(left);
    node.classList.toggle("mock-timer--low", left <= 10 * 60 * 1000);
    if (left <= 0) submit(true, false);
  }

  /**
   * 시험 화면의 시계를 시작한다.
   */
  function startTimer() {
    window.clearInterval(timer);
    tick();
    if (run) timer = window.setInterval(tick, 1000);
  }

  /**
   * 한 과목에 몇 문제가 있는지 센다.
   *
   * @param subject 과목 주소
   * @returns 문항 수
   */
  function countOf(subject) {
    return rows.filter(function (row) { return row.subject === subject; }).length;
  }

  /**
   * 답안지와 과목 탭을 만든다.
   */
  function buildOmr() {
    const omr = find("[data-omr]");
    const tabs = find("[data-tabs]");
    const subjects = [];
    rows.forEach(function (row) { if (subjects.indexOf(row.subject) < 0) subjects.push(row.subject); });
    omrButtons = [];
    tabButtons = subjects.map(function (subject) {
      const tab = make("button", "btn", subjectName(subject));
      tab.type = "button";
      tab.dataset.subject = subject;
      tab.addEventListener("click", function () {
        go(rows.findIndex(function (row) { return row.subject === subject; }));
      });
      return tab;
    });
    tabs.replaceChildren.apply(tabs, tabButtons);
    const groups = subjects.map(function (subject) {
      const group = make("div", "omr__group", "");
      const grid = make("div", "sheet__grid", "");
      group.dataset.subject = subject;
      group.appendChild(make("strong", "omr__title", subjectName(subject)));
      rows.forEach(function (row, index) {
        if (row.subject !== subject) return;
        const button = make("button", "sheet__number", String(row.number));
        button.type = "button";
        button.addEventListener("click", function () { go(index); });
        omrButtons[index] = button;
        grid.appendChild(button);
      });
      group.appendChild(grid);
      return group;
    });
    omr.replaceChildren.apply(omr, groups);
  }

  /**
   * 옆으로 넘기는 줄에서 버튼이 가운데 오게 넘긴다.
   *
   * @param button 줄 안의 버튼
   */
  function center(button) {
    const strip = button.parentElement;
    const gap = button.getBoundingClientRect().left - strip.getBoundingClientRect().left;
    strip.scrollLeft += gap - (strip.clientWidth - button.offsetWidth) / 2;
  }

  /**
   * 답안지에서 지금 번호가 안 보이면 답안지 안에서 가운데로 넘긴다.
   */
  function showNow() {
    const sheet = find(".sheet");
    const now = omrButtons[run.index].getBoundingClientRect();
    const box = sheet.getBoundingClientRect();
    const top = Math.max(box.top, 0);
    const bottom = Math.min(box.bottom, window.innerHeight);
    if (now.top < top || now.bottom > bottom) sheet.scrollTop += (now.top + now.bottom - top - bottom) / 2;
  }

  /**
   * 지금 문제, 답안지, 탭, 시계 밑의 글을 그린다.
   */
  function render() {
    const row = rows[run.index];
    const question = row.question;
    const picked = run.answers[question.id];
    const nodes = question.choices.map(function (choice, i) {
      const button = make("button", "choices__item", "");
      button.type = "button";
      button.setAttribute("aria-pressed", picked === i + 1 ? "true" : "false");
      button.classList.toggle("choices__item--picked", picked === i + 1);
      button.appendChild(make("span", "choices__number", MARKS[i]));
      button.appendChild(make("span", "", choice));
      button.addEventListener("click", function () { pick(i + 1); });
      return button;
    });
    const choices = find("[data-choices]");
    const flag = find("[data-flag]");

    find("[data-number]").textContent = subjectName(row.subject) + " " + row.number + " / " + countOf(row.subject);
    find("[data-question]").textContent = question.question;
    window.Hanip.swapButtons(choices, nodes);
    flag.setAttribute("aria-pressed", run.flags[question.id] ? "true" : "false");
    flag.textContent = run.flags[question.id] ? "다시 볼 문제로 표시됨" : "다시 볼 문제로 표시";
    find("[data-answered-count]").textContent = "답한 문제 " + Object.keys(run.answers).length + " / " + rows.length;
    find("[data-flag-count]").textContent = Object.keys(run.flags).length ? "다시 볼 문제 " + Object.keys(run.flags).length : "";
    find("[data-prev-question]").disabled = run.index === 0;
    find("[data-next-question]").disabled = run.index === rows.length - 1;
    omrButtons.forEach(function (button, index) {
      const item = rows[index];
      const answered = !!run.answers[item.question.id];
      const flagged = !!run.flags[item.question.id];
      button.classList.toggle("sheet__number--answered", answered);
      button.classList.toggle("sheet__number--flag", flagged);
      button.classList.toggle("sheet__number--now", index === run.index);
      button.setAttribute("aria-label", subjectName(item.subject) + " " + item.number + "번 "
        + (answered ? "답함" : "미응답") + (flagged ? ", 다시 볼 문제" : ""));
      button.setAttribute("aria-current", index === run.index ? "true" : "false");
    });
    find("[data-omr]").dataset.now = row.subject;
    tabButtons.forEach(function (tab) {
      const subject = tab.dataset.subject;
      const done = rows.filter(function (item) { return item.subject === subject && run.answers[item.question.id]; }).length;
      tab.textContent = subjectName(subject) + " " + done + "/" + countOf(subject);
      tab.setAttribute("aria-pressed", subject === row.subject ? "true" : "false");
    });
    document.querySelectorAll(".omr__group").forEach(function (group) {
      group.classList.toggle("omr__group--now", group.dataset.subject === row.subject);
    });
    center(omrButtons[run.index]);
    center(tabButtons.find(function (tab) { return tab.dataset.subject === row.subject; }));
  }

  /**
   * 문제로 간다.
   *
   * @param index 0부터 센 문제 번호
   */
  function go(index) {
    if (index < 0 || index >= rows.length) return;
    run.index = index;
    saveRun();
    render();
    window.Hanip.showTop(find(".solve__head"));
    showNow();
  }

  /**
   * 보기를 고른다. 이미 고른 보기를 다시 누르면 답을 지운다.
   *
   * @param number 1부터 센 보기 번호
   */
  function pick(number) {
    const id = rows[run.index].question.id;
    if (run.answers[id] === number) delete run.answers[id];
    else run.answers[id] = number;
    saveRun();
    render();
  }

  /**
   * 풀이를 시작한다.
   *
   * @param fresh true 면 새로 시작하고 false 면 저장된 풀이를 잇는다
   */
  function enter(fresh) {
    if (fresh) {
      run = { startedAt: Date.now(), index: 0, answers: {}, flags: {} };
      saveRun();
    }
    buildOmr();
    show("exam");
    render();
    showNow();
    startTimer();
  }

  /**
   * 점수를 계산한다.
   *
   * @param answers 문제 id 와 고른 보기 번호
   * @returns 과목별 점수와 평균, 합격 여부
   */
  function grade(answers) {
    const subjects = [];
    rows.forEach(function (row) {
      let subject = subjects.find(function (item) { return item.key === row.subject; });
      if (!subject) {
        subject = { key: row.subject, total: 0, correct: 0 };
        subjects.push(subject);
      }
      subject.total += 1;
      if (answers[row.question.id] === row.question.answer) subject.correct += 1;
    });
    subjects.forEach(function (subject) { subject.score = subject.correct / subject.total * 100; });
    const average = subjects.reduce(function (sum, subject) { return sum + subject.score; }, 0) / subjects.length;
    const failed = subjects.filter(function (subject) { return subject.score < PASS_EACH; });
    return {
      subjects: subjects,
      average: average,
      failed: failed,
      pass: failed.length === 0 && average >= PASS_AVERAGE,
      answers: answers,
    };
  }

  /**
   * 제출 확인 창을 연다.
   */
  function openConfirm() {
    const left = rows.length - Object.keys(run.answers).length;
    const flagged = Object.keys(run.flags).length;
    find("[data-confirm-text]").textContent = (left > 0
      ? "아직 풀지 않은 문제가 " + left + "개 있어요."
      : "모든 문제에 답했어요.")
      + (flagged > 0 ? " 다시 볼 문제로 표시한 것이 " + flagged + "개예요." : "")
      + " 제출하면 답을 고칠 수 없어요.";
    find("[data-confirm]").showModal();
  }

  /**
   * 답안을 제출하고 결과를 보여 준다. 고른 답은 정답률을 세려고 서버에도 보낸다.
   *
   * @param auto true 면 시간이 다 돼서 자동으로 낸 것이다
   * @param away true 면 창을 닫은 사이에 시간이 다 된 것이다. 안 푼 문제를 틀린 문제에 넣지 않는다
   */
  function submit(auto, away) {
    if (!run) return;
    window.clearInterval(timer);
    const dialog = find("[data-confirm]");
    if (dialog.open) dialog.close();
    result = grade(run.answers);
    result.auto = auto;
    run = null;
    clearRun();
    store.writePicks(LAST_KEY, result.answers);
    if (Object.keys(result.answers).length) {
      window.Hanip.api.send("/api/mock/" + n + "/answers", result.answers).catch(function () {});
    }
    store.setCert(page.dataset.certKey);
    store.recordMock(n, Math.round(result.average), result.pass, rows
      .filter(function (row) { return result.answers[row.question.id]; })
      .map(function (row) {
        return { id: row.question.id, ok: result.answers[row.question.id] === row.question.answer, subject: row.topic.split("/")[0] };
      }), away ? [] : rows
      .filter(function (row) { return !result.answers[row.question.id]; })
      .map(function (row) { return row.question.id; }));
    resetReview();
    showResult();
  }

  /**
   * 점수 막대를 만든다.
   *
   * @param subject 과목 점수
   * @returns 막대 줄
   */
  function bar(subject) {
    const item = make("li", "bars__item", "");
    const track = make("span", "bars__track", "");
    const fill = make("span", "bars__fill" + (subject.score < PASS_EACH ? " bars__fill--fail" : ""), "");
    fill.style.width = subject.score + "%";
    track.appendChild(fill);
    if (PASS_EACH) track.appendChild(make("span", "bars__line", ""));
    item.appendChild(make("strong", "bars__name", subjectName(subject.key)));
    item.appendChild(track);
    item.appendChild(make("span", "bars__value", subject.correct + "/" + subject.total + " · " + Math.round(subject.score) + "점"
      + (subject.score < PASS_EACH ? " 과락" : "")));
    return item;
  }

  /**
   * 오답 다시 보기의 문제 하나를 만든다.
   *
   * @param row 문제 줄
   * @returns 문제 목록의 줄
   */
  function reviewItem(row) {
    const question = row.question;
    const mine = result.answers[question.id];
    const right = mine === question.answer;
    const item = make("li", "review__item", "");
    const head = make("div", "review__head", "");
    const choices = make("div", "review__choices", "");
    const keyBox = make("p", "keys", "");
    const link = make("a", "link", question.vizStep ? "그림 " + question.vizStep + "단계에서 보기" : "이론 글 보기");
    const report = make("span", "meta", "오류 제보 ");
    const copy = make("button", "link meta link--button", "메일 주소 복사");

    head.appendChild(make("strong", "", subjectName(row.subject) + " " + row.number + "번"));
    head.appendChild(make("span", right ? "review__state review__state--right" : "review__state review__state--wrong",
      right ? "정답" : mine ? "틀림" : "미응답"));
    question.choices.forEach(function (choice, i) {
      const line = make("p", "review__choice", "");
      const isRight = i + 1 === question.answer;
      const isMine = i + 1 === mine;
      line.appendChild(make("span", "", MARKS[i] + " " + choice));
      line.appendChild(make("span", "choices__tag", isRight ? "정답" : isMine ? "내 답" : ""));
      line.classList.toggle("review__choice--right", isRight);
      line.classList.toggle("review__choice--wrong", isMine && !isRight);
      choices.appendChild(line);
    });
    keyBox.setAttribute("aria-label", "계산기 키 순서");
    window.Hanip.keyLine(keyBox, question.keys);
    link.href = "/" + row.topic + "/" + (question.vizStep ? "#step-" + question.vizStep : "");
    report.append(make("span", "nowrap", page.dataset.email), " · 문제 번호 ", make("span", "nowrap", question.id));
    copy.type = "button";
    copy.dataset.copy = page.dataset.email;
    item.appendChild(head);
    item.appendChild(make("p", "review__question", question.question));
    item.appendChild(choices);
    item.appendChild(make("p", "", question.explanation));
    if (question.source) item.appendChild(make("p", "meta", "근거 · " + question.source));
    item.appendChild(keyBox);
    const links = make("p", "review__links", "");
    links.appendChild(link);
    links.appendChild(report);
    links.appendChild(copy);
    item.appendChild(links);
    return item;
  }

  /**
   * 오답 다시 보기 목록을 그린다.
   */
  function showReview() {
    const list = rows.filter(function (row) {
      return (reviewAll || result.answers[row.question.id] !== row.question.answer) && matches(row);
    });
    const pages = Math.max(1, Math.ceil(list.length / PAGE_SIZE));
    reviewPage = Math.min(reviewPage, pages - 1);
    const from = reviewPage * PAGE_SIZE;
    const box = find("[data-review]");
    const nodes = list.slice(from, from + PAGE_SIZE).map(reviewItem);
    if (!nodes.length) {
      nodes.push(make("li", "sub", reviewQuery || reviewSubject ? "찾는 문제가 없어요." : "틀린 문제가 없어요. 잘했어요."));
    }
    box.replaceChildren.apply(box, nodes);
    find("[data-review-count]").textContent = list.length
      ? list.length + "문항 중 " + (from + 1) + "–" + Math.min(from + PAGE_SIZE, list.length) : "";
    showPages(pages);
    document.querySelectorAll("[data-show]").forEach(function (button) {
      button.setAttribute("aria-pressed", (button.dataset.show === "all") === reviewAll ? "true" : "false");
    });
  }

  /**
   * 검색어와 과목에 맞는 문제인지 본다. 검색어는 띄어쓰기로 나눈 낱말이 모두 들어 있어야 맞다.
   *
   * @param row 문제 줄
   * @returns 맞으면 true
   */
  function matches(row) {
    const question = row.question;
    if (reviewSubject && row.subject !== reviewSubject) return false;
    if (!reviewQuery) return true;
    const text = [subjectName(row.subject) + " " + row.number + "번", question.question, question.explanation,
      question.source || ""].concat(question.choices).join(" ").toLowerCase();
    return reviewQuery.split(/\s+/).every(function (word) { return text.indexOf(word) >= 0; });
  }

  /**
   * 오답 다시 보기의 쪽 번호를 그린다.
   *
   * @param pages 전체 쪽 수
   */
  function showPages(pages) {
    const nav = find("[data-review-pages]");
    const buttons = [];

    function add(label, page, disabled, name) {
      const button = make("button", "btn pages__item", label);
      button.type = "button";
      button.disabled = disabled;
      if (name) button.setAttribute("aria-label", name);
      if (page === reviewPage && !name) button.setAttribute("aria-current", "page");
      button.addEventListener("click", function () {
        reviewPage = page;
        showReview();
        find("[data-review-section]").scrollIntoView();
      });
      buttons.push(button);
    }

    add("이전", reviewPage - 1, reviewPage === 0, "이전 쪽");
    for (let page = 0; page < pages; page++) add(String(page + 1), page, false, "");
    add("다음", reviewPage + 1, reviewPage === pages - 1, "다음 쪽");
    nav.replaceChildren.apply(nav, buttons);
    nav.hidden = pages < 2;
  }

  /**
   * 오답 다시 보기의 검색과 과목 선택을 처음으로 돌린다.
   */
  function resetReview() {
    reviewAll = false;
    reviewQuery = "";
    reviewSubject = "";
    reviewPage = 0;
    find("[data-review-search]").value = "";
    find("[data-review-subject]").value = "";
  }

  /**
   * 결과 화면을 그린다.
   */
  function showResult() {
    const average = Math.round(result.average);
    const note = result.pass
      ? (PASS_EACH ? "모든 과목이 40점 이상이고 평균이 " : "합격선 60점을 넘었어요. 점수는 ") + average + "점이에요."
      : result.failed.length
        ? "과락 과목이 있어요: " + result.failed.map(function (subject) {
          return subjectName(subject.key) + " " + Math.round(subject.score) + "점";
        }).join(", ")
        : "평균 " + average + "점으로 합격선 " + PASS_AVERAGE + "점에 못 미쳤어요.";
    const verdict = find("[data-verdict]");
    const bars = find("[data-bars]");

    verdict.textContent = (result.pass ? "합격" : "불합격") + " · 평균 " + average + "점";
    verdict.classList.toggle("mock-result__verdict--fail", !result.pass);
    find("[data-verdict-note]").textContent = (result.auto ? "시간이 다 돼서 자동으로 제출됐어요. " : "") + note;
    bars.replaceChildren.apply(bars, result.subjects.map(bar));
    window.Hanip.recommend(rows
      .filter(function (row) { return result.answers[row.question.id] !== row.question.answer; })
      .map(function (row) { return row.question.id; }));
    showReview();
    show("result");
  }

  /**
   * 마지막으로 제출한 답안의 결과를 다시 보여 준다.
   */
  function openLast() {
    result = grade(store.readPicks(LAST_KEY));
    resetReview();
    showResult();
  }

  /**
   * 시작 화면에 지난 기록과 이어 풀기 버튼을 보여 준다.
   */
  function showIntro() {
    const last = store.load().mocks[String(n)];
    const resume = find("[data-resume]");
    run = readRun();
    if (run && remaining() <= 0) {
      submit(true, true);
      return;
    }
    find("[data-last-result]").textContent = last
      ? "지난 기록: " + last.date + " 평균 " + last.avg + "점, " + (last.pass ? "합격" : "불합격")
      : "";
    find("[data-last-open]").hidden = !last || !store.readPicks(LAST_KEY);
    const start = find("[data-start]");
    const state = find("[data-run-state]");
    resume.hidden = !run;
    start.textContent = run ? "처음부터 다시 시작" : "시작하기";
    start.classList.toggle("btn--primary", !run);
    state.hidden = !run;
    state.textContent = run ? "풀던 시험이 있어요. 답한 문제 " + Object.keys(run.answers).length + " / " + rows.length
      + " · 남은 시간 " + clock(remaining()) + ". 창을 닫아도 시간은 흘러요." : "";
    show("intro");
  }

  find("[data-start]").addEventListener("click", function () {
    if (!run) {
      enter(true);
      return;
    }
    find("[data-reset-text]").textContent = "지금까지 답한 " + Object.keys(run.answers).length
      + "문항, 다시 볼 문제 표시, 남은 시간이 지워져요. 되돌릴 수 없어요.";
    find("[data-reset]").showModal();
  });
  find("[data-reset-cancel]").addEventListener("click", function () { find("[data-reset]").close(); });
  find("[data-reset-ok]").addEventListener("click", function () {
    find("[data-reset]").close();
    clearRun();
    enter(true);
  });
  find("[data-last-open]").addEventListener("click", openLast);
  find("[data-resume]").addEventListener("click", function () { enter(false); });
  find("[data-retry]").addEventListener("click", function () {
    window.scrollTo(0, 0);
    showIntro();
  });
  find("[data-prev-question]").addEventListener("click", function () { go(run.index - 1); });
  find("[data-next-question]").addEventListener("click", function () { go(run.index + 1); });
  find("[data-flag]").addEventListener("click", function () {
    const id = rows[run.index].question.id;
    if (run.flags[id]) delete run.flags[id];
    else run.flags[id] = true;
    saveRun();
    render();
  });
  find("[data-submit-open]").addEventListener("click", openConfirm);
  find("[data-confirm-cancel]").addEventListener("click", function () { find("[data-confirm]").close(); });
  find("[data-confirm-ok]").addEventListener("click", function () { submit(false, false); });
  document.querySelectorAll("[data-show]").forEach(function (button) {
    button.addEventListener("click", function () {
      reviewAll = button.dataset.show === "all";
      reviewPage = 0;
      showReview();
    });
  });

  find("[data-review-search]").addEventListener("input", function (event) {
    reviewQuery = event.target.value.trim().toLowerCase();
    reviewPage = 0;
    showReview();
  });
  find("[data-review-subject]").addEventListener("change", function (event) {
    reviewSubject = event.target.value;
    reviewPage = 0;
    showReview();
  });

  store.setCert(page.dataset.certKey);
  document.addEventListener("cert:change", function (event) {
    if (event.detail !== page.dataset.certKey) location.href = "/mock/";
  });

  fetch("/api/mock/" + n)
    .then(function (response) {
      if (!response.ok) throw new Error("load");
      return response.json();
    })
    .then(function (mock) {
      mock.sections.forEach(function (section) {
        section.questions.forEach(function (question, i) {
          const topic = question.concept.indexOf("/") < 0 ? section.subject + "/" + question.concept : question.concept;
          rows.push({ subject: section.subject, topic: topic, number: i + 1, question: question });
        });
      });
      find("[data-load-message]").hidden = true;
      showIntro();
    })
    .catch(function () {
      find("[data-load-message]").textContent = "문제를 불러오지 못했어요. 새로고침해 주세요.";
    });
})();