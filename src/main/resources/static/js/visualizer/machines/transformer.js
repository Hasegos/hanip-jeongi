/* =============================
  transformer.js — 변압기 2.5D 그림
  - CS Flow viz25 처럼 이 파일에는 단계(STEPS)와 장면(scene)만 둔다.
  - 단계의 제목 · 설명 · 알림 글은 검색에 잡히도록 HTML 의 <li data-step> 에 있고 여기서 읽는다.
  - 문제 풀이의 "그림 N단계에서 보기"는 figure:go(detail = 0부터 센 단계)로 들어온다.
  ============================= */

(function () {
  "use strict";

  const mount = document.getElementById("visualizer-container");
  if (!mount) return;

  const GOALS = [
    "변압기가 무엇으로 이루어졌는지 말할 수 있다",
    "왜 교류에서만 동작하는지 설명할 수 있다",
    "권수비로 전압과 전류를 구할 수 있다"
  ];

  const STEPS = [
    {
      key: "parts", name: "구조", kind: "원리",
      hud: [["1차 코일", "200회", ""], ["2차 코일", "100회", ""], ["전원", "꺼짐", ""]],
      deltas: [["+", "철심 하나에 코일 두 개"]]
    },
    {
      key: "ac", name: "교류 연결", kind: "원리", goal: 0,
      hud: [["1차 전압", "220 V", "good"], ["2차", "열어 둠", ""], ["1차 전류", "아주 작음", ""]],
      deltas: [["+", "1차에 교류 220 V"], ["~", "1차에 작은 여자전류"]]
    },
    {
      key: "flux", name: "자속", kind: "원리", goal: 0,
      hud: [["1차 전압", "220 V", ""], ["자속", "계속 바뀜", "good"]],
      deltas: [["+", "철심을 도는 자속"], ["~", "크기와 방향이 번갈아 바뀜"]]
    },
    {
      key: "turns", name: "감은 수", kind: "원리", goal: 1,
      hud: [["1바퀴", "1.1 V", "good"], ["2차 전압", "110 V", "good"], ["권수비 a", "2", ""]],
      deltas: [["+", "2차에 110 V"], ["~", "두 코일 모두 1바퀴에 1.1 V"]]
    },
    {
      key: "load", name: "부하 연결", kind: "원리", goal: 2,
      hud: [["2차 전류", "10 A", "good"], ["1차 전류", "5 A", "good"], ["전력", "1,100 W", ""]],
      deltas: [["+", "부하 11 Ω"], ["~", "전류는 전압과 거꾸로"]]
    },
    {
      key: "dc", name: "직류", kind: "함정", goal: 2,
      hud: [["1차", "직류", "bad"], ["2차 전압", "0 V", "bad"], ["1차 전류", "매우 큼", "bad"]],
      deltas: [["-", "자속의 변화"], ["-", "2차 전압"], ["+", "1차 과전류"]]
    },
    {
      key: "summary", name: "정리", kind: "정리", goal: 2,
      hud: [["권수비 a", "2", "good"], ["전압", "220 : 110", ""], ["전류", "5 : 10", ""]],
      deltas: [["~", "전압은 감은 수대로, 전류는 거꾸로"]]
    }
  ];

  /**
   * 요소의 글을 viz25 가 읽는 표기로 바꾼다. <code> 같은 한 겹 태그만 살린다.
   *
   * @param node 글을 담은 요소
   * @returns 태그를 글자로 적은 표기
   */
  function markup(node) {
    return Array.from(node.childNodes).map(function (child) {
      if (child.nodeType === Node.TEXT_NODE) {
        return child.textContent.replace(/&/g, "&amp;").replace(/</g, "&lt;");
      }
      return "<" + child.localName + ">" + child.textContent + "</" + child.localName + ">";
    }).join("").trim();
  }

  STEPS.forEach(function (step) {
    const item = document.querySelector("[data-step='" + step.key + "']");
    const note = item.querySelector("[data-callout]");
    step.title = item.querySelector("h3").textContent;
    step.body = markup(item.querySelector("[data-body]"));
    if (note) {
      step.callout = {
        kind: note.dataset.callout,
        title: note.querySelector("b").textContent,
        body: markup(note.querySelector("span"))
      };
    }
  });

  const OUT_X = 112, OUT_Y = 102, IN_X = 66, IN_Y = 58, DX = 28, DY = -17;
  const MID_X = 89, MID_Y = 80;

  /**
   * 점 목록으로 면 하나를 그린다.
   *
   * @param g     그릴 부모 요소
   * @param k     그리기 도구
   * @param d     path 의 d
   * @param fill  채움색
   * @param shade 그늘 진하기 (0~1)
   */
  function face(g, k, d, fill, shade) {
    g.appendChild(k.el("path", {
      d: d, fill: fill, stroke: "var(--s-calm)", "stroke-width": 1.6,
      "stroke-linejoin": "round", "fill-rule": "evenodd"
    }));
    if (shade) g.appendChild(k.el("path", { d: d, fill: "var(--deep)", opacity: shade }));
  }

  /**
   * 입체 철심을 그린다. 윗면, 오른쪽 면, 창 안쪽 면, 앞면 순서다.
   *
   * @param g 그릴 부모 요소
   * @param k 그리기 도구
   */
  function core(g, k) {
    const x = OUT_X, y = OUT_Y, ix = IN_X, iy = IN_Y;
    face(g, k, "M" + -x + "," + -y + "l" + DX + "," + DY + "h" + 2 * x + "l" + -DX + "," + -DY + "Z",
      "var(--t-calm)", 0);
    face(g, k, "M" + x + "," + -y + "l" + DX + "," + DY + "v" + 2 * y + "l" + -DX + "," + -DY + "Z",
      "var(--t-calm)", 0.22);
    face(g, k, "M" + -ix + "," + -iy + "H" + (DX - ix) + "V" + (iy + DY) + "L" + -ix + "," + iy + "Z",
      "var(--t-calm)", 0.22);
    face(g, k, "M" + -ix + "," + iy + "L" + (DX - ix) + "," + (iy + DY) + "H" + ix + "V" + iy + "Z",
      "var(--t-calm)", 0.1);
    face(g, k, "M" + -x + "," + -y + "H" + x + "V" + y + "H" + -x + "Z"
      + "M" + -ix + "," + -iy + "V" + iy + "H" + ix + "V" + -iy + "Z", "var(--t-calm)", 0);
  }

  /**
   * 철심 다리 하나에 코일을 감는다. 선 하나가 20회다.
   *
   * @param g     그릴 부모 요소
   * @param k     그리기 도구
   * @param left  다리 왼쪽 끝 x
   * @param count 그릴 선 수
   * @param tone  색 이름
   * @param mark  강조할 선 번호. 없으면 -1
   */
  function coil(g, k, left, count, tone, mark) {
    const width = OUT_X - IN_X;
    const gap = 100 / count;
    for (let i = 0; i < count; i++) {
      const top = -50 + gap * (i + 0.5) - 3;
      const hot = i === mark;
      g.appendChild(k.el("path", {
        d: "M" + (left - 6) + "," + top + "L" + (left + width + 5) + "," + (top + 6) + "l16,-10",
        fill: "none", stroke: "var(--s-" + tone + ")", "stroke-width": hot ? 8 : 4.5,
        "stroke-linecap": "round", "stroke-linejoin": "round",
        opacity: mark < 0 || hot ? 1 : 0.4
      }));
    }
  }

  /**
   * 자속을 철심 가운데 길을 따라 그린다. 교류는 양쪽 화살표와 움직이는 점, 직류는 한쪽 화살표다.
   *
   * @param g    그릴 부모 요소
   * @param k    그리기 도구
   * @param ac   교류인지
   * @param move 점의 위치 (0~1). 없으면 점을 그리지 않는다
   */
  function flux(g, k, ac, move) {
    const corners = [[-MID_X, -MID_Y], [MID_X, -MID_Y], [MID_X, MID_Y], [-MID_X, MID_Y]];
    corners.forEach(function (from, i) {
      const to = corners[(i + 1) % 4];
      const shrink = 0.12;
      k.link(g, {
        x1: from[0] + (to[0] - from[0]) * shrink, y1: from[1] + (to[1] - from[1]) * shrink,
        x2: to[0] - (to[0] - from[0]) * shrink, y2: to[1] - (to[1] - from[1]) * shrink,
        tone: "warn", w: 3.2, dash: ac ? "9 6" : "2 7", op: ac ? 1 : 0.55,
        arrow: ac ? "both" : "end", t: move, ring: "warn", ringR: 5
      });
    });
  }

  /**
   * 전원 · 전압계 · 부하 블록과 코일에 닿는 전선 두 줄을 그린다.
   *
   * @param g 그릴 부모 요소
   * @param k 그리기 도구
   * @param o { side(-1 왼쪽 · 1 오른쪽), name, value, tone, state, rise, wire(전선 색), open }
   */
  function device(g, k, o) {
    const cx = o.side * 226, edge = o.side * 176, coilX = o.side * (o.side < 0 ? 118 : 130);
    [-44, 44].forEach(function (y) {
      k.line(g, { x1: coilX, y1: y, x2: edge, y2: y, tone: o.wire, w: 2.6 });
      k.line(g, { x1: edge, y1: y, x2: cx, y2: y < 0 ? -24 : 28, tone: o.wire, w: 2.6 });
    });
    k.box(g, {
      cx: cx, cy: 0, hw: 54, hh: 30, body: 24, tone: o.tone, state: o.state, rise: o.rise
    });
    k.text(g, { x: cx, y: -o.rise, text: o.name, size: 11, bold: true });
    k.text(g, { x: cx, y: 82, text: o.value, size: 13, bold: true, tone: o.tone });
  }

  window.Hanip.viz = window.Hanip.viz25.stage({
    mount: mount,
    title: "변압기의 원리",
    pad: 14,
    aspect: 1.45,
    goals: GOALS,
    steps: STEPS,
    legend: [
      { tone: "accent", text: "1차 코일" },
      { tone: "ok", text: "2차 코일" },
      { tone: "warn", text: "자속" },
      { tone: "calm", text: "철심" }
    ],

    /**
     * 가운데 철심과 두 코일, 왼쪽 전원, 오른쪽 전압계 · 부하를 그린다.
     *
     * @param svg  그릴 SVG 부모 요소
     * @param step 지금 단계
     * @param prev 이전 단계
     * @param t    이전 단계에서 지금으로 가는 진행도 (0~1)
     * @param k    그리기 도구
     */
    scene: function (svg, step, prev, t, k) {
      const key = step.key;
      const dc = key === "dc";
      const rise = 7 * k.back(k.seg(t, 0, 0.7));
      const turns = key === "turns";

      core(svg, k);
      if (key !== "parts") {
        const moving = key === "ac" || key === "flux" || key === "turns" || key === "load";
        flux(svg, k, !dc, moving ? k.ez(t) * 0.5 + 0.25 : undefined);
      }
      coil(svg, k, -OUT_X, 10, "accent", turns ? 4 : -1);
      coil(svg, k, IN_X, 5, "ok", turns ? 2 : -1);

      const live = key === "parts" ? "calm" : (dc ? "bad" : "accent");
      device(svg, k, {
        side: -1, name: dc ? "직류 전원" : "교류 전원",
        value: key === "parts" ? "꺼짐" : (dc ? "직류 220 V" : "220 V"),
        tone: live, wire: live,
        state: key === "ac" || dc ? "now" : (key === "parts" ? "idle" : "done"),
        rise: key === "ac" || dc ? rise : 0
      });

      const loaded = key === "load" || key === "summary";
      const secondary = { parts: "0 V", ac: "?", flux: "?", dc: "0 V" }[key] || "110 V";
      device(svg, k, {
        side: 1, name: loaded ? "부하 11 Ω" : "전압계",
        value: secondary,
        tone: dc ? "bad" : (secondary === "110 V" ? "ok" : "calm"), wire: dc ? "calm" : "ok",
        state: turns || key === "load" ? "now" : (secondary === "110 V" ? "done" : "idle"),
        rise: turns || key === "load" ? rise : 0
      });

      k.text(svg, { x: -96, y: -146, text: "1차 200회", size: 12, bold: true, tone: "accent" });
      k.text(svg, { x: 104, y: -146, text: "2차 100회", size: 12, bold: true, tone: "ok" });

      const middle = {
        parts: ["전선 연결", "없음"],
        ac: ["2차는", "열어 둠"],
        flux: ["자속 Φ", "계속 변함"],
        turns: ["a = 2", "(200÷100)"],
        load: ["전력은", "양쪽 같음"],
        dc: ["자속", "안 변함"],
        summary: ["권수비", "a = 2"]
      }[key];
      middle.forEach(function (line, i) {
        k.text(svg, {
          x: 8, y: -14 + i * 26, text: line, size: 11, bold: i === 0,
          tone: dc || key === "parts" ? "bad" : undefined, plate: true
        });
      });

      const below = {
        parts: ["코일 두 개는 철심만 함께 씁니다"],
        flux: ["바뀌는 자속이 있어야 전압이 생깁니다"],
        turns: ["1차  200회 × 1.1 V = 220 V", "2차  100회 × 1.1 V = 110 V"],
        load: ["220 V × 5 A = 110 V × 10 A"],
        dc: ["1차에 큰 전류 → 과열"],
        summary: ["V₁/V₂ = N₁/N₂ = I₂/I₁ = a"]
      }[key] || [];
      below.forEach(function (line, i) {
        k.text(svg, {
          x: 0, y: 134 + i * 28, text: line, size: 12, bold: true,
          tone: dc ? "bad" : undefined, op: k.seg(t, 0.2 + i * 0.2, 0.6 + i * 0.2)
        });
      });

      if (loaded) {
        k.text(svg, { x: -150, y: -64, text: "I₁ = 5 A", size: 11, bold: true, plate: true });
        k.text(svg, { x: 158, y: -64, text: "I₂ = 10 A", size: 11, bold: true, plate: true });
      }
    }
  });

  /* 버튼 · 펼치기 · 링크의 Space 는 재생이 아니라 그 요소가 쓴다 */
  document.getElementById("panel-visualizer").addEventListener("keydown", function (event) {
    if (event.key === " " && event.target.closest("button, summary, a")) event.stopPropagation();
  });

  mount.addEventListener("figure:go", function (event) {
    document.querySelector("[data-tab='visualizer']").click();
    window.Hanip.viz.stop();
    window.Hanip.viz.goto(event.detail);
  });
})();