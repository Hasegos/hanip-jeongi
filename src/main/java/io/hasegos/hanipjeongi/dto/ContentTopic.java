package io.hasegos.hanipjeongi.dto;

import java.time.LocalDate;

/**
 * 콘텐츠 JSON 의 이론 페이지 한 건 ({@code content/topics/{과목}/{slug}.json}).
 *
 * @param subject         과목 주소 (폴더 이름과 같아야 한다)
 * @param concept         개념 이름 (파일 이름과 같아야 한다)
 * @param title           제목
 * @param metaDescription 검색 · 공유용 설명
 * @param published       발행 여부. 교재 대조 전인 글은 false 로 둔다
 * @param updatedOn       콘텐츠를 마지막으로 고친 날 (sitemap.xml 의 lastmod)
 */
public record ContentTopic(String subject, String concept, String title, String metaDescription,
                           Boolean published, LocalDate updatedOn) {

    /**
     * 페이지 주소를 만든다.
     *
     * @return {@code /과목/개념/}
     */
    public String path() {
        return "/" + subject + "/" + concept + "/";
    }
}
