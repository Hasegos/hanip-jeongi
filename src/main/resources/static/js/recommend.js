/* recommend.js — 틀린 문제가 모인 이론에 복습 추천을 붙인다 (이론 목록, 홈, 모의고사 결과) */

(function () {
  "use strict";

  const store = window.Hanip.store;
  const MIN_WRONG = 2;
  const MAX_TOPICS = 5;
  const box = document.querySelector("[data-recommend]");
  let topics = null;
  let picked = null;

  /**
   * 이론마다 딸린 문제와 정답률을 한 번만 받아 둔다.
   *
   * @returns 이론 목록을 담은 Promise
   */
  function load() {
    topics = topics || fetch("/api/rates/topics").then(function (response) {
      if (!response.ok) throw new Error(response.status);
      return response.json();
    }).catch(function () {
      topics = null;
      return [];
    });
    return topics;
  }

  /**
   * 틀린 문제가 2개 이상인 이론을 많이 틀린 순으로 5개까지 고른다. 수가 같으면 전체 정답률이 낮은 이론이 먼저다.
   *
   * @param all   이론 목록
   * @param wrong 틀린 문제 id 들
   * @returns 고른 이론 [{ path, title, wrong, rate }]
   */
  function choose(all, wrong) {
    const cert = store.cert();
    return all.filter(function (topic) { return topic.certs.indexOf(cert) >= 0; })
      .map(function (topic) {
        return {
          path: topic.path,
          title: topic.title,
          wrong: topic.questions.filter(function (id) { return wrong.indexOf(id) >= 0; }).length,
          rate: topic.rate === null ? 101 : topic.rate,
        };
      })
      .filter(function (topic) { return topic.wrong >= MIN_WRONG; })
      .sort(function (a, b) { return b.wrong - a.wrong || a.rate - b.rate; })
      .slice(0, MAX_TOPICS);
  }

  /**
   * 이론 목록의 제목 옆에 별표를 붙이고, 고르지 않은 줄의 별표는 뗀다.
   *
   * @param chosen 고른 이론
   */
  function markTiles(chosen) {
    document.querySelectorAll(".tile .star").forEach(function (star) { star.remove(); });
    chosen.forEach(function (topic) {
      const title = document.querySelector('.tile[href="' + topic.path + '"] strong');
      if (!title) return;
      const star = document.createElement("span");
      star.className = "star";
      star.textContent = "★ 복습 추천";
      title.append(" ", star);
    });
  }

  /**
   * 홈과 모의고사 결과의 복습 추천 이론 목록을 그린다.
   *
   * @param chosen 고른 이론
   */
  function showList(chosen) {
    box.hidden = !chosen.length;
    box.querySelector("ul").replaceChildren.apply(box.querySelector("ul"), chosen.map(function (topic) {
      const item = document.createElement("li");
      const link = document.createElement("a");
      const count = document.createElement("span");
      item.className = "review-topics__item";
      link.className = "link";
      link.href = topic.path;
      link.textContent = topic.title;
      count.className = "meta";
      count.textContent = "틀린 문제 " + topic.wrong + "개";
      item.append(link, count);
      return item;
    }));
  }

  /**
   * 틀린 문제 id 를 돌려준다. 따로 받은 문제가 있으면 그것만 쓴다.
   *
   * @returns 문제 id 들
   */
  function wrongIds() {
    return picked || store.load().wrong;
  }

  /**
   * 고른 자격증의 틀린 문제로 복습 추천을 다시 그린다.
   */
  function show() {
    const ready = wrongIds().length < MIN_WRONG ? Promise.resolve([]) : load();
    ready.then(function (all) {
      const chosen = choose(all, wrongIds());
      markTiles(chosen);
      if (box) showList(chosen);
    });
  }

  /**
   * 저장된 기록 대신 받은 문제로 복습 추천을 그린다.
   *
   * @param ids 틀린 문제 id 들
   */
  function showFor(ids) {
    picked = ids;
    show();
  }

  window.Hanip.recommend = showFor;
  document.addEventListener("cert:change", show);
  window.addEventListener("pageshow", function (event) { if (event.persisted) show(); });
})();