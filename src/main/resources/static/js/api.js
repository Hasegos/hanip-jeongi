/* api.js — 답 · 추천 API 호출 (이론 · 문제풀이 · 모의고사 화면) */

(function () {
  "use strict";

  /**
   * 서버에 POST 한다.
   *
   * @param url  API 주소
   * @param body 보낼 값. 없으면 본문 없이 보낸다
   * @returns 응답을 담은 Promise. 실패 응답이면 거절한다
   */
  function send(url, body) {
    const options = { method: "POST", headers: { "Content-Type": "application/json" } };
    if (body) options.body = JSON.stringify(body);
    return fetch(url, options).then(function (response) {
      if (!response.ok) throw new Error(response.status);
      return response;
    });
  }

  /**
   * 서버에 POST 하고 JSON 응답을 받는다.
   *
   * @param url  API 주소
   * @param body 보낼 값. 없으면 본문 없이 보낸다
   * @returns 응답 JSON 을 담은 Promise. 실패 응답이면 거절한다
   */
  function post(url, body) {
    return send(url, body).then(function (response) { return response.json(); });
  }

  /**
   * 문제의 전체 풀이 현황을 글로 바꾼다.
   *
   * @param result 답 API 의 응답
   * @returns 풀이 현황 글. 푼 사람이 적어 비어 있으면 빈 글자
   */
  function solveText(result) {
    return result.solved === null ? "" : result.solved + "명이 풀었고 " + result.rate + "%가 맞혔어요";
  }

  /**
   * 추천 버튼의 눌림과 추천수를 바꾼다.
   *
   * @param button 추천 버튼
   * @param like   추천 상태 { liked, count }
   */
  function showLike(button, like) {
    button.setAttribute("aria-pressed", String(like.liked));
    button.querySelector("[data-like-count]").textContent = like.count || "";
  }

  /**
   * 추천 버튼에 켜고 끄는 동작을 붙인다.
   *
   * @param button   추천 버튼. data-like 가 API 주소다
   * @param onChange 바뀐 추천 상태를 받는다 (API 주소, 상태). 없어도 된다
   */
  function bindLike(button, onChange) {
    const message = button.parentElement.querySelector("[data-like-message]");
    button.addEventListener("click", function () {
      const url = button.dataset.like;
      button.disabled = true;
      message.textContent = "";
      post(url)
        .then(function (like) {
          if (button.dataset.like === url) showLike(button, like);
          if (onChange) onChange(url, like);
        })
        .catch(function () {
          if (button.dataset.like === url) message.textContent = "지금은 반영할 수 없어요";
        })
        .finally(function () { button.disabled = false; });
    });
  }

  window.Hanip = window.Hanip || {};
  window.Hanip.api = { send: send, post: post, solveText: solveText, showLike: showLike, bindLike: bindLike };
})();