package io.hasegos.hanipjeongi.common.util;

/**
 * 사이트 절대 주소를 두는 곳. 도메인이 정해지면 여기와 {@code static/robots.txt}, Host 허용 목록을 바꾼다.
 */
public final class SiteUrls {

    public static final String BASE = "http://localhost:8083";

    /**
     * 인스턴스 생성을 막는다.
     */
    private SiteUrls() {
    }
}
