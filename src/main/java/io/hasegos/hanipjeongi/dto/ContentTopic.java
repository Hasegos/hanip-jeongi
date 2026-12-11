package io.hasegos.hanipjeongi.dto;

import java.time.LocalDate;
import java.util.Objects;

/**
 * 이론 페이지의 메타 정보 ({@code content/topics/{과목}/{slug}.json}).
 *
 * @param subject     과목 주소
 * @param concept     개념 이름
 * @param title       페이지 제목
 * @param description 검색 결과에 보일 설명
 * @param updatedOn   본문이나 문제를 마지막으로 고친 날
 */
public record ContentTopic(String subject, String concept, String title, String description,
                           LocalDate updatedOn) {

    /**
     * 필수 값을 검사한다.
     */
    public ContentTopic {
        Objects.requireNonNull(subject, "subject");
        Objects.requireNonNull(concept, "concept");
        Objects.requireNonNull(title, "title");
        Objects.requireNonNull(description, "description");
        Objects.requireNonNull(updatedOn, "updatedOn");
    }

    /**
     * 페이지 주소를 만든다.
     *
     * @return {@code /과목/개념/}
     */
    public String path() {
        return "/" + subject + "/" + concept + "/";
    }
}
