/* store.js — 학습 기록과 자격증 선택 */

(function () {
  "use strict";

  const STATE_KEY = "hanip.state";
  const CERT_KEY = "hanip.cert";
  const CERTS = ["craftsman", "industrial", "engineer"];
  const ENOUGH = 20;

  /**
   * 저장된 글자를 읽는다.
   *
   * @param key localStorage 키
   * @returns 저장된 글자. 읽지 못하면 null
   */
  function read(key) {
    try {
      return localStorage.getItem(key);
    } catch (e) {
      return null;
    }
  }

  /**
   * 글자를 저장한다.
   *
   * @param key localStorage 키
   * @param value 저장할 글자
   */
  function write(key, value) {
    try {
      localStorage.setItem(key, value);
    } catch (e) {
    }
  }

  /**
   * 푼 수와 맞힌 수가 올바른지 본다.
   *
   * @param record { solved, correct } 를 가진 값
   * @returns 둘 다 정수이고 0 <= 맞힌 수 <= 푼 수이면 true
   */
  function counted(record) {
    return Number.isInteger(record.solved) && Number.isInteger(record.correct)
      && record.correct >= 0 && record.solved >= record.correct;
  }

  /**
   * 저장 글자를 학습 상태로 바꾸고 형식이 틀린 값은 버린다.
   *
   * @param text 저장된 JSON 글자. 없으면 null
   * @returns 형식 검사를 마친 학습 상태
   */
  function parse(text) {
    const state = { done: [], solved: 0, correct: 0, wrong: [], exam: "", subjects: {}, mocks: {} };
    let saved;
    try {
      saved = JSON.parse(text) || {};
    } catch (e) {
      return state;
    }

    if (Array.isArray(saved.done)) {
      state.done = saved.done.filter(Number.isInteger);
    }
    if (Array.isArray(saved.wrong)) {
      state.wrong = saved.wrong.filter(function (id) { return typeof id === "string"; });
    }
    if (counted(saved)) {
      state.solved = saved.solved;
      state.correct = saved.correct;
    }
    Object.keys(saved.subjects || {}).forEach(function (key) {
      const record = saved.subjects[key];
      if (/^[a-z]+$/.test(key) && record && counted(record)) {
        state.subjects[key] = { solved: record.solved, correct: record.correct };
      }
    });
    Object.keys(saved.mocks || {}).forEach(function (key) {
      const record = saved.mocks[key];
      if (/^[1-9]\d{0,2}$/.test(key) && record && typeof record.pass === "boolean"
        && Number.isInteger(record.avg) && record.avg >= 0 && record.avg <= 100
        && /^\d{4}-\d{2}-\d{2}$/.test(record.date)) {
        state.mocks[key] = { avg: record.avg, pass: record.pass, date: record.date };
      }
    });
    if (/^\d{4}-\d{2}-\d{2}$/.test(saved.exam)) {
      state.exam = saved.exam;
    }
    return state;
  }

  /**
   * 고른 자격증의 학습 상태를 두는 키를 돌려준다.
   *
   * @returns localStorage 키
   */
  function stateKey() {
    return cert() === "industrial" ? STATE_KEY : STATE_KEY + "." + cert();
  }

  /**
   * 고른 자격증의 학습 상태를 읽는다.
   *
   * @returns 학습 상태
   */
  function load() {
    return parse(read(stateKey()));
  }

  /**
   * 고른 자격증의 학습 상태를 저장한다.
   *
   * @param state 저장할 학습 상태
   */
  function save(state) {
    write(stateKey(), JSON.stringify(state));
  }

  /**
   * 푼 문제 하나를 학습 상태에 더한다. 맞히면 틀린 문제 목록에서 뺀다.
   *
   * @param state 학습 상태
   * @param id 문제 id
   * @param ok 맞혔는지 여부
   * @param subject 과목 주소
   */
  function add(state, id, ok, subject) {
    state.solved += 1;
    if (ok) state.correct += 1;
    state.wrong = state.wrong.filter(function (item) { return item !== id; });
    if (!ok) state.wrong.push(id);
    const total = state.subjects[subject] || { solved: 0, correct: 0 };
    total.solved += 1;
    if (ok) total.correct += 1;
    state.subjects[subject] = total;
  }

  /**
   * 푼 문제 하나를 기록한다.
   *
   * @param id 문제 id
   * @param ok 맞혔는지 여부
   * @param subject 과목 주소
   */
  function record(id, ok, subject) {
    const state = load();
    add(state, id, ok, subject);
    save(state);
  }

  /**
   * 저장해 둔 답안을 읽고 형식이 틀린 값은 버린다.
   *
   * @param key localStorage 키
   * @returns 문제 id 와 고른 보기 번호(1 ~ 4). 저장한 적이 없으면 null
   */
  function readPicks(key) {
    let saved;
    try {
      saved = JSON.parse(read(key));
    } catch (e) {
      return null;
    }
    if (!saved || typeof saved !== "object") return null;
    const picks = {};
    Object.keys(saved).forEach(function (id) {
      if (Number.isInteger(saved[id]) && saved[id] >= 1 && saved[id] <= 4) picks[id] = saved[id];
    });
    return picks;
  }

  /**
   * 답안을 저장한다.
   *
   * @param key   localStorage 키
   * @param picks 문제 id 와 고른 보기 번호
   */
  function writePicks(key, picks) {
    write(key, JSON.stringify(picks));
  }

  /**
   * 오늘 날짜를 이 기기의 시간대로 돌려준다.
   *
   * @returns YYYY-MM-DD
   */
  function today() {
    const now = new Date();
    return new Date(now - now.getTimezoneOffset() * 60000).toISOString().slice(0, 10);
  }

  /**
   * 모의고사 결과를 기록한다. 같은 회차의 점수는 가장 최근 결과로 바꾼다.
   *
   * @param n 회차
   * @param avg 평균 점수 (0 ~ 100 정수)
   * @param pass 합격 여부
   * @param picks 답한 문제들 [{ id, ok, subject }]. 푼 수, 정답률, 틀린 문제에 함께 더한다
   * @param blanks 답하지 않은 문제 id 들. 틀린 문제에만 더한다
   */
  function recordMock(n, avg, pass, picks, blanks) {
    const state = load();
    state.mocks[String(n)] = { avg: avg, pass: pass, date: today() };
    picks.forEach(function (pick) { add(state, pick.id, pick.ok, pick.subject); });
    blanks.forEach(function (id) { if (state.wrong.indexOf(id) < 0) state.wrong.push(id); });
    save(state);
  }

  /**
   * 정답률로 합격선을 견줄 만큼 풀었는지 본다. 실제 시험의 한 과목이 20문항이다.
   *
   * @param solved 과목에서 푼 문항 수
   * @returns 20문항 이상이면 true
   */
  function enough(solved) {
    return solved >= ENOUGH;
  }

  /**
   * 풀던 모의고사의 남은 시간을 돌려준다.
   *
   * @param n       회차
   * @param minutes 시험 시간(분)
   * @returns 남은 시간(분). 시간이 끝났으면 0, 풀던 시험이 없으면 null
   */
  function runLeft(n, minutes) {
    let run;
    try {
      run = JSON.parse(read("hanip.mock." + n));
    } catch (e) {
      return null;
    }
    if (!run || !Number.isInteger(run.startedAt) || !Number.isInteger(run.index)) return null;
    return Math.max(0, Math.ceil(minutes - (Date.now() - run.startedAt) / 60000));
  }

  /**
   * 고른 자격증을 돌려준다.
   *
   * @returns 자격증 키
   */
  function cert() {
    const saved = read(CERT_KEY);
    return CERTS.indexOf(saved) < 0 ? "industrial" : saved;
  }

  /**
   * 자격증 선택을 저장한다.
   *
   * @param value 자격증 키
   */
  function setCert(value) {
    write(CERT_KEY, value);
  }

  /**
   * 계산기 키 순서를 칩 단위로 묶는다. 이어진 숫자와 소수점은 칩 하나로 합친다.
   *
   * @param sequence 공백으로 나눈 키 순서
   * @returns 칩에 쓸 글자 배열
   */
  function keyChips(sequence) {
    const chips = [];
    let number = false;
    sequence.split(" ").filter(Boolean).forEach(function (key) {
      const digit = /^[0-9.]$/.test(key);
      if (digit && number) chips[chips.length - 1] += key;
      else chips.push(key);
      number = digit;
    });
    return chips;
  }

  /**
   * 계산기 키 순서를 계산해 결과를 돌려준다. 각도는 도(degree) 단위다.
   *
   * 지원하는 키: 숫자, 소수점, + − × ÷ ( ), x², √(바로 뒤 숫자나 괄호 하나), π, cos, ×10ˣ, S⇔D, =.
   * 모르는 키가 있거나 식이 맞지 않으면 null 이다.
   *
   * @param sequence 공백으로 나눈 키 순서
   * @returns 계산 결과. 계산할 수 없으면 null
   */
  function calc(sequence) {
    const keys = keyChips(sequence).filter(function (key) { return key !== "=" && key !== "S⇔D"; });
    let at = 0;

    function peek() { return keys[at]; }

    function primary() {
      const key = keys[at++];
      if (key === undefined) throw new Error("끝");
      if (key === "−") return -primary();
      if (key === "(") {
        const inner = expression();
        if (keys[at++] !== ")") throw new Error("괄호");
        return inner;
      }
      if (key === "√") return Math.sqrt(primary());
      if (key === "cos") return Math.cos(primary() * Math.PI / 180);
      if (key === "π") return Math.PI;
      if (/^[0-9.]+$/.test(key)) {
        let value = Number(key);
        if (peek() === "×10ˣ") {
          at++;
          const sign = peek() === "−" ? (at++, -1) : 1;
          value *= Math.pow(10, sign * Number(keys[at++]));
        }
        return value;
      }
      throw new Error("모르는 키");
    }

    function factor() {
      let value = primary();
      while (peek() === "x²") { at++; value *= value; }
      return value;
    }

    function term() {
      let value = factor();
      while (peek() === "×" || peek() === "÷") {
        const op = keys[at++];
        const right = factor();
        value = op === "×" ? value * right : value / right;
      }
      return value;
    }

    function expression() {
      let value = term();
      while (peek() === "+" || peek() === "−") {
        const op = keys[at++];
        const right = term();
        value = op === "+" ? value + right : value - right;
      }
      return value;
    }

    try {
      const value = expression();
      return at === keys.length && isFinite(value) ? value : null;
    } catch (error) {
      return null;
    }
  }

  /**
   * 계산 결과를 짧은 글로 바꾼다. 아주 작은 값은 ×10 거듭제곱으로 쓴다.
   *
   * @param value 계산 결과
   * @returns 보일 글
   */
  function formatValue(value) {
    if (value !== 0 && Math.abs(value) < 0.001) {
      const power = Math.floor(Math.log10(Math.abs(value)));
      const digits = Number((value / Math.pow(10, power)).toPrecision(4));
      const sup = String(power).replace(/-/g, "⁻").replace(/[0-9]/g, function (d) { return "⁰¹²³⁴⁵⁶⁷⁸⁹"[d]; });
      return digits + "×10" + sup;
    }
    return String(Number(value.toPrecision(6)));
  }

  const SPECIAL_KEYS = ["x²", "√", "×10ˣ", "S⇔D", "π", "cos"];
  const OPERATORS = ["+", "−", "×", "÷"];

  /**
   * 계산기 키 순서를 읽기 쉬운 식 한 줄로 그린다. 헷갈리는 키만 키캡으로 남기고 끝에 결과를 붙인다.
   *
   * @param box      그릴 요소
   * @param sequence 공백으로 나눈 키 순서
   */
  function keyLine(box, sequence) {
    const chips = keyChips(sequence || "");
    const line = document.createElement("code");
    let text = "";
    let prev = "";

    function flush() {
      if (text) line.appendChild(document.createTextNode(text));
      text = "";
    }

    line.className = "keys__line";
    chips.forEach(function (key) {
      if (key === "=") return;
      if (SPECIAL_KEYS.indexOf(key) >= 0) {
        flush();
        const cap = document.createElement("kbd");
        cap.textContent = key;
        line.appendChild(cap);
      } else if (OPERATORS.indexOf(key) >= 0 && prev && prev !== "(" && OPERATORS.indexOf(prev) < 0 && prev !== "×10ˣ") {
        text += " " + key + " ";
      } else {
        text += key;
      }
      prev = key;
    });
    const value = calc(sequence || "");
    if (value !== null) text += " = " + formatValue(value);
    flush();

    const label = document.createElement("span");
    label.className = "keys__label";
    label.textContent = "계산기";
    box.replaceChildren(label, line);
    box.hidden = chips.length === 0;
  }

  /**
   * 상자의 버튼을 새로 만든 것으로 바꾼다. 상자 안에 있던 키보드 위치는 같은 순번의 버튼으로 옮긴다.
   *
   * @param box   버튼을 담은 요소
   * @param nodes 새 버튼들
   */
  function swapButtons(box, nodes) {
    const at = Array.from(box.children).indexOf(document.activeElement);
    box.replaceChildren.apply(box, nodes);
    if (at >= 0 && nodes[at]) nodes[at].focus({ preventScroll: true });
  }

  /**
   * 문제의 첫머리가 화면 위로 벗어나 있으면 그 자리로 화면을 올린다.
   *
   * @param node 문제의 첫 줄
   */
  function showTop(node) {
    if (node.getBoundingClientRect().top < 0) node.scrollIntoView({ block: "start" });
  }

  window.Hanip = window.Hanip || {};
  window.Hanip.swapButtons = swapButtons;
  window.Hanip.showTop = showTop;
  window.Hanip.keyChips = keyChips;
  window.Hanip.keyLine = keyLine;
  window.Hanip.formatValue = formatValue;
  window.Hanip.calc = calc;
  window.Hanip.store = {
    load: load,
    save: save,
    record: record,
    recordMock: recordMock,
    enough: enough,
    runLeft: runLeft,
    readPicks: readPicks,
    writePicks: writePicks,
    cert: cert,
    setCert: setCert,
  };
})();