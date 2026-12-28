"""링크 미리보기(OG) 이미지를 만든다.

사용법: python scripts/gen_og_images.py [--force]
content/topics 의 이론 제목과 SiteNav.java 의 과목 이름을 읽어 static/img/og 에 쓴다.
이미 있는 이미지는 건너뛴다. 제목을 바꿨으면 --force 로 전부 다시 만든다.
Pillow 와 Windows 글꼴 Noto Sans KR 이 필요하다.
"""
import json
import math
import re
import sys
from pathlib import Path

from PIL import Image, ImageDraw, ImageFont

ROOT = Path(__file__).resolve().parents[1]
RES = ROOT / "src/main/resources"
OUT = RES / "static/img/og"
NAV = ROOT / "src/main/java/io/hasegos/hanipjeongi/common/util/SiteNav.java"
SCALE = 2
WIDTH, HEIGHT = 1200, 630
BG, TEXT, SUB, ACCENT = "#f6f6f5", "#1c1c1b", "#55554f", "#9a4a14"
GRAY = ("#ffffff", "#efefee", "#e2e2df", "#bdbdb8")
YELLOW = ("#ffd35c", "#e9b93f", "#cf9b2a", "#8a5a0a")


def font(size, weight):
    """Noto Sans KR 을 크기와 굵기에 맞춰 연다."""
    result = ImageFont.truetype("C:/Windows/Fonts/NotoSansKR-VF.ttf", size * SCALE)
    result.set_variation_by_axes([weight])
    return result


def curve(a, b, c):
    """2차 베지에 곡선의 점 목록을 돌려준다."""
    points = []
    for i in range(41):
        t = i / 40
        points.append(tuple((1 - t) ** 2 * a[k] + 2 * (1 - t) * t * b[k] + t * t * c[k] for k in (0, 1)))
    return points


def corner(cx, cy, start):
    """반지름 24 인 모서리의 점 목록을 돌려준다."""
    angles = [math.radians(start + 90 * i / 40) for i in range(41)]
    return [(cx + 24 * math.cos(a), cy + 24 * math.sin(a)) for a in angles]


def stroke(draw, points, color, width):
    """이음매가 보이지 않게 점마다 원을 찍으며 선을 긋는다."""
    draw.line(points, fill=color, width=round(width))
    for x, y in points:
        draw.ellipse((x - width / 2, y - width / 2, x + width / 2, y + width / 2), fill=color)


def mascot(draw, x, y, size):
    """왼쪽 위가 (x, y) 인 마스코트를 그린다."""
    k = size * SCALE / 160

    def place(points):
        return [(x * SCALE + px * k, y * SCALE + py * k) for px, py in points]

    body = place(corner(44, 54, 180) + curve((96, 30), (96, 52), (116, 52)) + curve((116, 52), (122, 68), (140, 66))
                 + corner(116, 126, 0) + corner(44, 126, 90))
    draw.polygon(body, fill="#ffd35c")
    stroke(draw, body + body[:1], "#8a5a0a", 9 * k)
    for line in (curve((56, 94), (66, 84), (76, 94)), curve((96, 94), (106, 84), (116, 94)),
                 curve((74, 114), (86, 126), (98, 114))):
        stroke(draw, place(line), "#5a3a06", 9 * k)


def block(draw, cx, ground, height, colors):
    """바닥 중심이 (cx, ground) 인 2.5D 블록을 그린다."""
    cx, ground, height, hw, hh = (v * SCALE for v in (cx, ground, height, 84, 42))
    top = ground - height
    draw.polygon([(cx - hw, ground), (cx, ground + hh), (cx, top + hh), (cx - hw, top)], fill=colors[1], outline=colors[3])
    draw.polygon([(cx, ground + hh), (cx + hw, ground), (cx + hw, top), (cx, top + hh)], fill=colors[2], outline=colors[3])
    draw.polygon([(cx, top - hh), (cx + hw, top), (cx, top + hh), (cx - hw, top)], fill=colors[0], outline=colors[3])


def split(draw, title, face, width):
    """제목을 너비에 맞춰 단어 단위로 나눈다. 가운뎃점은 앞 단어에 붙인다."""
    lines = [""]
    for word in title.replace(" · ", "\u00a0· ").split(" "):
        joined = (lines[-1] + " " + word).strip(" ")
        if draw.textlength(joined, font=face) <= width or not lines[-1]:
            lines[-1] = joined
        else:
            lines.append(word)
    return lines


def wrap(draw, title):
    """제목이 세 줄 안에 드는 가장 큰 글꼴과, 줄 길이가 고른 줄 목록을 돌려준다."""
    for size in (64, 56, 48):
        face = font(size, 700)
        width = 600 * SCALE
        lines = split(draw, title, face, width)
        if len(lines) > 3:
            continue
        while width > 0:
            width -= 10 * SCALE
            narrow = split(draw, title, face, width)
            if len(narrow) > len(lines) or max(draw.textlength(line, font=face) for line in narrow) > width:
                break
            lines = narrow
        return face, size, lines
    raise ValueError("제목이 너무 깁니다: " + title)


def card(path, label, title, foot, home=False):
    """이미지 한 장을 그려 저장한다."""
    image = Image.new("RGB", (WIDTH * SCALE, HEIGHT * SCALE), BG)
    draw = ImageDraw.Draw(image)
    if home:
        mascot(draw, 730, 130, 400)
    else:
        for i, height in reversed(list(enumerate((70, 130, 190, 250)))):
            block(draw, 800 + i * 122, 650 - i * 61, height, YELLOW if i == 2 else GRAY)
    mascot(draw, 60, 40, 64)
    draw.text((136 * SCALE, 72 * SCALE), "한입전기", font=font(34, 700), fill=TEXT, anchor="lm")
    draw.text((64 * SCALE, 196 * SCALE), label, font=font(28, 600), fill=ACCENT, anchor="lm")
    face, size, lines = wrap(draw, title)
    for i, line in enumerate(lines):
        draw.text((64 * SCALE, (232 + i * size * 1.35) * SCALE), line, font=face, fill=TEXT)
    draw.text((64 * SCALE, 566 * SCALE), foot, font=font(26, 400), fill=SUB)
    path.parent.mkdir(parents=True, exist_ok=True)
    image.resize((WIDTH, HEIGHT), Image.Resampling.LANCZOS).quantize(128).save(path, optimize=True)


def main():
    """대표, 과목, 이론 페이지 이미지를 만든다."""
    source = NAV.read_text(encoding="utf-8").split("MENU =")[0]
    names = {slug: name for name, slug in re.findall(r'new NavLink\("([^"]+)", "/([a-z]+)/"\)', source)}
    jobs = [("home", "전기 필기", "막힌 개념을 그림으로 풀어요", "이론 · 문제풀이 · 모의고사 · 3주 계획", True)]
    jobs += [(slug, "과목별 이론", name, "그림 해설 · 유형 문제", False) for slug, name in names.items()]
    jobs += [("exam/" + key, "무료 필기 준비", name, "과목 · 합격 기준 · 3주 계획", False)
             for name, key in re.findall(r'new NavLink\("([^"]+)", "/exam/([a-z]+)/"\)', NAV.read_text(encoding="utf-8"))]
    for file in sorted((RES / "content/topics").glob("*/*.json")):
        topic = json.loads(file.read_text(encoding="utf-8"))
        jobs.append((topic["subject"] + "/" + topic["concept"], names[topic["subject"]], topic["title"],
                     "그림 해설 · 유형 문제", False))
    made = 0
    for name, label, title, foot, home in jobs:
        path = OUT / (name + ".png")
        if path.exists() and "--force" not in sys.argv:
            continue
        card(path, label, title, foot, home)
        made += 1
    print("생성 %d, 전체 %d" % (made, len(jobs)))


if __name__ == "__main__":
    main()