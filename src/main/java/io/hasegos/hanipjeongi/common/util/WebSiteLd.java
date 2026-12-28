package io.hasegos.hanipjeongi.common.util;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 사이트 이름을 schema.org WebSite JSON-LD 로 만드는 유틸. 홈 한 곳에만 넣는다.
 */
public final class WebSiteLd {

    /**
     * 인스턴스 생성을 막는다.
     */
    private WebSiteLd() {
    }

    /**
     * 사이트 이름과 홈 주소를 담은 WebSite 를 만든다.
     *
     * @param baseUrl 끝 슬래시가 없는 사이트 주소
     * @return JSON-LD 로 직렬화할 맵
     */
    public static Map<String, Object> build(String baseUrl) {
        Map<String, Object> ld = new LinkedHashMap<>();
        ld.put("@context", "https://schema.org");
        ld.put("@type", "WebSite");
        ld.put("name", SiteNav.SITE_NAME);
        ld.put("alternateName", "한입 전기");
        ld.put("url", baseUrl + "/");
        ld.put("inLanguage", "ko");
        return ld;
    }
}