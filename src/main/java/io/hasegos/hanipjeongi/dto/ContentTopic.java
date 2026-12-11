package io.hasegos.hanipjeongi.dto;

import java.time.LocalDate;

/**
 * 콘텐츠 JSON 의 이론 페이지 한 건 ({@code content/topics/{과목}/{slug}.json}).
 *
 * @param subject         과목 주소 (폴더 이름과 같아야 한다)
 * @param concept         개념 이름 (파일 이름과 같아야 한다)
 * @param chapter         과목 안의 장 이름
 * @param title           제목
 * @param lead            제목 아래 도입 글
 * @param summary         과목 목록에 보일 짧은 말
 * @param metaDescription 검색 · 공유용 설명
 * @param updatedOn       콘텐츠를 마지막으로 고친 날 (sitemap.xml 의 lastmod)
 */
public record ContentTopic(String subject, String concept, String chapter, String title, String lead,
                           String summary, String metaDescription, LocalDate updatedOn) {

    /**
     * 페이지 주소를 만든다.
     *
     * @return {@code /과목/개념/}
     */
    public String path() {
        return "/" + subject + "/" + concept + "/";
    }
}