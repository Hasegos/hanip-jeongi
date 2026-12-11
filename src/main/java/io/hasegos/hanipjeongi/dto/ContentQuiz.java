package io.hasegos.hanipjeongi.dto;

import java.util.List;
import java.util.Objects;

/**
 * 개념 하나의 문제 묶음 ({@code content/quiz/{과목}/{slug}.json}).
 *
 * @param concept   개념 이름
 * @param subject   과목 주소
 * @param questions 문제 목록
 */
public record ContentQuiz(String concept, String subject, List<ContentQuestion> questions) {

    /**
     * 필수 값과 문제 id 중복을 검사한다.
     *
     * @throws IllegalArgumentException 같은 id 가 둘 이상일 때
     */
    public ContentQuiz {
        Objects.requireNonNull(concept, "concept");
        Objects.requireNonNull(subject, "subject");
        questions = List.copyOf(Objects.requireNonNull(questions, "questions"));
        if (questions.stream().map(ContentQuestion::id).distinct().count() != questions.size()) {
            throw new IllegalArgumentException(concept + ": duplicate question id");
        }
    }
}