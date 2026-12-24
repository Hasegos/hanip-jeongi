package io.hasegos.hanipjeongi.dto;

import io.hasegos.hanipjeongi.common.util.OgImages;
import io.hasegos.hanipjeongi.common.util.SiteNav;
import io.hasegos.hanipjeongi.common.util.SiteUrls;

import java.util.Map;

/**
 * 페이지 head 에 쓰는 메타 정보. head 조각({@code fragments/head})이 읽는다.
 *
 * @param title        제목 (og 제목에도 쓴다)
 * @param description  설명, 없으면 null
 * @param canonicalUrl 정식 주소 (절대 URL)
 * @param breadcrumbLd 이동 경로 JSON-LD, 없으면 null
 * @param ldJson       본문 JSON-LD, 없으면 null
 * @param noindex      검색 색인에서 뺄지
 */
public record PageMeta(String title, String description, String canonicalUrl,
                       Map<String, Object> breadcrumbLd, Map<String, Object> ldJson, boolean noindex) {

    /**
     * 문구가 고정된 페이지의 메타를 만든다.
     *
     * @param path        사이트 안 경로 (슬래시로 시작)
     * @param title       사이트 이름을 뺀 제목
     * @param description 설명, 없으면 null
     * @param noindex     검색 색인에서 뺄지
     * @return 페이지 메타
     */
    public static PageMeta of(String path, String title, String description, boolean noindex) {
        return new PageMeta(title + " · " + SiteNav.SITE_NAME, description, SiteUrls.BASE + path,
                null, null, noindex);
    }

    /**
     * 링크 미리보기 이미지의 주소를 돌려준다.
     *
     * @return 절대 URL
     */
    public String ogImage() {
        return OgImages.url(canonicalUrl.substring(SiteUrls.BASE.length()));
    }
}