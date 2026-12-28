"""문제와 이론의 정답률 순위를 출력한다 (운영자용).

사용법: python scripts/rates.py [사이트 주소] [개수]
예: python scripts/rates.py https://example.com 20
주소를 생략하면 http://localhost:8083, 개수를 생략하면 10 이다. 문제는 10명 이상 푼 것, 이론은
딸린 문제의 답이 10개 이상 모인 것만 나온다. 집계는 10분마다 바뀐다.
"""
import json
import re
import sys
import urllib.request


def get(base, path):
    """API 의 JSON 응답을 돌려준다."""
    with urllib.request.urlopen(base + path, timeout=30) as response:
        return json.load(response)


def show(title, rows, size):
    """정답률이 낮은 순과 높은 순으로 출력한다. rows 는 (정답률, 푼 수, 이름) 목록이다."""
    print(f"\n[{title}] 집계된 {len(rows)}개")
    for label, ordered in (("낮은 순", sorted(rows)), ("높은 순", sorted(rows, key=lambda row: (-row[0], -row[1])))):
        print(f"- 정답률 {label}")
        for rate, solved, name in ordered[:size]:
            print(f"  {rate:3d}%  {solved}명  {name}" if title == "문제" else f"  {rate:3d}%  답 {solved}개  {name}")


def main():
    base = (sys.argv[1] if len(sys.argv) > 1 else "http://localhost:8083").rstrip("/")
    size = int(sys.argv[2]) if len(sys.argv) > 2 else 10
    texts = {item["question"]["id"]: item["question"]["question"] for item in get(base, "/api/quiz")}
    rates = get(base, "/api/rates/questions")
    for n in sorted({found[1] for found in (re.match(r"mk(\d+)-", key) for key in rates) if found}):
        texts.update({question["id"]: question["question"]
                      for section in get(base, f"/api/mock/{n}")["sections"] for question in section["questions"]})
    show("문제", [(r["rate"], r["solved"], f"{key}  {texts.get(key, '')}") for key, r in rates.items()], size)
    topics = [t for t in get(base, "/api/rates/topics") if t["rate"] is not None]
    show("이론", [(t["rate"], t["solved"], f"{t['title']}  {t['path']}") for t in topics], size)


if __name__ == "__main__":
    main()