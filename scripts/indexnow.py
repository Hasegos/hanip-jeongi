"""배포로 바뀐 이론 페이지 주소를 IndexNow(Bing 등 참여 검색 엔진)에 알린다.

사용법: git diff --name-only HEAD^1 HEAD | python scripts/indexnow.py
첫 배포: git ls-files src/main/resources/content/topics | python scripts/indexnow.py
사이트 주소는 HANIP_BASE_URL 환경변수나 저장소 루트의 .env 에서 읽는다. https 주소가 아니면 보내지 않는다.
키 파일은 src/main/resources/static/{KEY}.txt 이고 사이트 루트에 공개된다. 키는 비밀이 아니다.
알림이 실패해도 배포는 이미 끝났으므로 이유만 출력하고 종료 코드 0 으로 끝낸다.
"""
import json
import os
import re
import sys
import urllib.request

KEY = "f78316764a524e7d7f1213187c29ee45"
ENDPOINT = "https://api.indexnow.org/indexnow"
PAGE_RE = re.compile(
    r"^src/main/resources/(?:content/(?:topics|quiz)|templates/topics)/([a-z]+)/([a-z0-9-]+)\.(?:json|html)$")
FIGURE_RE = re.compile(
    r"^src/main/resources/templates/figures/([a-z]+)/([a-z0-9-]+)-(?:figure|steps)\.html$")


def base_url():
    """사이트 주소를 환경변수, .env 순서로 찾는다. 없으면 빈 글자를 돌려준다."""
    value = os.environ.get("HANIP_BASE_URL", "")
    if not value and os.path.exists(".env"):
        with open(".env", encoding="utf-8-sig") as env:
            for line in env:
                name, _, text = line.partition("=")
                if name.strip() == "HANIP_BASE_URL":
                    value = text.strip().strip("\"'")
    return value.rstrip("/")


def page_urls(base, files):
    """바뀐 파일 목록에서 지금 있는 이론 페이지의 주소만 골라 겹치지 않게 돌려준다."""
    urls = set()
    for line in files:
        match = PAGE_RE.match(line.strip()) or FIGURE_RE.match(line.strip())
        if match and os.path.exists("src/main/resources/content/topics/%s/%s.json" % match.groups()):
            urls.add("%s/%s/%s/" % (base, *match.groups()))
    return sorted(urls)


def main():
    base = base_url()
    if not base.startswith("https://"):
        print("IndexNow: HANIP_BASE_URL 이 https 주소가 아니라서 보내지 않음")
        return
    urls = page_urls(base, sys.stdin)
    if not urls:
        print("IndexNow: 알릴 페이지 없음")
        return
    body = json.dumps({
        "host": base[len("https://"):],
        "key": KEY,
        "keyLocation": f"{base}/{KEY}.txt",
        "urlList": urls,
    }).encode("utf-8")
    request = urllib.request.Request(ENDPOINT, data=body,
                                     headers={"Content-Type": "application/json; charset=utf-8"})
    try:
        with urllib.request.urlopen(request, timeout=30) as response:
            print(f"IndexNow: {len(urls)}개 알림, 응답 {response.status}")
    except Exception as e:
        print(f"IndexNow: 알림 실패 ({len(urls)}개): {e}")


if __name__ == "__main__":
    main()