package io.hasegos.hanipjeongi.common.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 사이트 절대 주소를 주는 곳. 정식 주소, 공유 메타, JSON-LD, sitemap.xml, robots.txt 가 같이 쓴다.
 */
@Component
public class SiteUrls {

    private final String base;

    /**
     * 사이트 주소를 받아 형식을 확인한다.
     *
     * @param base 끝 슬래시가 없는 주소 (예: {@code https://example.com})
     * @throws IllegalArgumentException 형식이 틀릴 때
     */
    public SiteUrls(@Value("${hanip.base-url}") String base) {
        if (!base.matches("https?://[a-z0-9.-]+(:\\d+)?")) {
            throw new IllegalArgumentException("HANIP_BASE_URL 은 https://example.com 처럼 끝 슬래시 없이 소문자로 적어야 합니다");
        }
        this.base = base;
    }

    /**
     * 사이트 주소를 돌려준다.
     *
     * @return 끝 슬래시가 없는 주소
     */
    public String base() {
        return base;
    }
}