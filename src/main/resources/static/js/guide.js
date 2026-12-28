/* guide.js — 이용 가이드: 학습 기록 저장, 불러오기, 지우기 */

(function () {
  "use strict";

  const APP = "hanip-jeongi";
  const RECORD = /^hanip\.(state(\.(craftsman|engineer))?|mock\.[1-9]\d{0,2}(\.last)?|cbt\.(craftsman|industrial|engineer)\.[a-z]+)$/;
  const MAX_SIZE = 1024 * 1024;

  /**
   * 화면에서 요소 하나를 찾는다.
   *
   * @param name data-record- 뒤의 이름
   * @returns 찾은 요소
   */
  function find(name) {
    return document.querySelector("[data-record-" + name + "]");
  }

  /**
   * 버튼 아래에 결과를 알린다.
   *
   * @param text 보일 글
   */
  function say(text) {
    find("message").textContent = text;
  }

  /**
   * 이 브라우저의 학습 기록을 모은다. 고른 자격증과 화면 색은 넣지 않는다.
   *
   * @returns 저장 키와 글자. 저장소를 읽지 못하면 빈 객체
   */
  function collect() {
    const data = {};
    try {
      Object.keys(localStorage).filter(function (key) { return RECORD.test(key); })
        .forEach(function (key) { data[key] = localStorage.getItem(key); });
    } catch (e) {
    }
    return data;
  }

  /**
   * 지금 학습 기록을 모두 지우고 받은 기록을 넣는다. 다 넣지 못하면 원래 기록으로 되돌린다.
   *
   * @param data 저장 키와 글자. 빈 객체면 지우기만 한다
   * @returns 성공하면 true
   */
  function replaceAll(data) {
    const before = collect();

    function put(next) {
      Object.keys(collect()).forEach(function (key) { localStorage.removeItem(key); });
      Object.keys(next).forEach(function (key) { localStorage.setItem(key, next[key]); });
    }

    try {
      put(data);
      return true;
    } catch (e) {
      try {
        put(before);
      } catch (error) {
      }
      return false;
    }
  }

  /**
   * 파일 글자에서 학습 기록만 꺼낸다. 이 사이트의 저장 키가 아니거나 값이 JSON 객체가 아니면 버린다.
   *
   * @param text 파일 글자
   * @returns 저장 키와 글자. 이 사이트에서 저장한 파일이 아니면 null
   */
  function parse(text) {
    const data = {};
    try {
      const file = JSON.parse(text);
      if (file.app !== APP || !file.data) return null;
      Object.keys(file.data).forEach(function (key) {
        if (!RECORD.test(key) || typeof file.data[key] !== "string") return;
        const value = JSON.parse(file.data[key]);
        if (value && typeof value === "object" && !Array.isArray(value)) data[key] = file.data[key];
      });
    } catch (e) {
      return null;
    }
    return Object.keys(data).length ? data : null;
  }

  /**
   * 지금 기록을 바꾸기 전에 확인을 받는다.
   *
   * @param title 창 제목
   * @param text  알릴 글
   * @param label 확인 버튼 글
   * @param run   확인하면 할 일
   */
  function confirm(title, text, label, run) {
    find("title").textContent = title;
    find("text").textContent = text;
    find("ok").textContent = label;
    find("ok").onclick = function () {
      find("confirm").close();
      run();
    };
    find("confirm").showModal();
  }

  /**
   * 학습 기록을 파일로 내려받게 한다.
   */
  function saveFile() {
    const data = collect();
    if (!Object.keys(data).length) {
      say("아직 저장된 기록이 없어요.");
      return;
    }
    const link = document.createElement("a");
    const date = new Date().toLocaleDateString("sv-SE");
    link.href = URL.createObjectURL(new Blob([JSON.stringify({ app: APP, saved: date, data: data })], { type: "application/json" }));
    link.download = "hanip-record-" + date + ".json";
    link.click();
    window.setTimeout(function () { URL.revokeObjectURL(link.href); }, 1000);
    say("파일을 저장했어요. 다른 기기에서 이 화면을 열고 불러오세요.");
  }

  /**
   * 고른 파일을 읽고, 맞는 파일이면 확인을 받아 기록을 바꾼다.
   *
   * @param file 고른 파일
   */
  function openFile(file) {
    if (file.size > MAX_SIZE) {
      say("한입전기에서 저장한 기록 파일이 아니에요.");
      return;
    }
    file.text().then(function (text) {
      const data = parse(text);
      if (!data) {
        say("한입전기에서 저장한 기록 파일이 아니에요.");
        return;
      }
      confirm("파일의 기록으로 바꿀까요?", "이 브라우저에 있는 세 자격증의 기록은 지워지고 파일의 기록만 남아요. 되돌릴 수 없어요.", "바꾸기", function () {
        say(replaceAll(data) ? "기록을 불러왔어요." : "기록을 저장하지 못했어요. 원래 기록은 그대로예요.");
      });
    }).catch(function () { say("파일을 읽지 못했어요."); });
  }

  find("save").addEventListener("click", saveFile);
  find("open").addEventListener("click", function () { find("file").click(); });
  find("file").addEventListener("change", function (event) {
    const file = event.target.files[0];
    event.target.value = "";
    if (file) openFile(file);
  });
  find("clear").addEventListener("click", function () {
    if (!Object.keys(collect()).length) {
      say("아직 저장된 기록이 없어요.");
      return;
    }
    confirm("학습 기록을 지울까요?", "세 자격증의 진도, 정답률, 틀린 문제, 시험일, 답안지, 모의고사 결과가 모두 지워져요. 되돌릴 수 없어요.", "모두 지우기", function () {
      say(replaceAll({}) ? "기록을 지웠어요." : "기록을 지우지 못했어요.");
    });
  });
  find("cancel").addEventListener("click", function () { find("confirm").close(); });
})();