package io.hasegos.hanipjeongi.dto;

import java.util.List;
import java.util.Objects;

/**
 * 모의고사 한 회 ({@code content/mock/{n}.json}). 이론 · 문제풀이 문제와 겹치지 않는 전용 문제를 담는다.
 *
 * @param cert     자격증 키
 * @param n        회차 (1부터, 파일 이름과 같아야 한다)
 * @param title    제목
 * @param minutes  제한 시간(분)
 * @param sections 과목별 문제. 시험에 나오는 순서다
 */
public record ContentMock(String cert, int n, String title, int minutes, List<Section> sections) {

    /**
     * 필수 값과 회차 · 시간을 검사한다.
     *
     * @throws IllegalArgumentException 회차나 시간이 1 보다 작을 때
     */
    public ContentMock {
        Objects.requireNonNull(cert, "cert");
        Objects.requireNonNull(title, "title");
        sections = List.copyOf(Objects.requireNonNull(sections, "sections"));
        if (n < 1 || minutes < 1) {
            throw new IllegalArgumentException("mock " + n + ": n, minutes 는 1 이상이어야 합니다");
        }
    }

    /**
     * 전체 문항 수를 돌려준다.
     *
     * @return 모든 과목의 문항 수 합
     */
    public int questionCount() {
        return sections.stream().mapToInt(section -> section.questions().size()).sum();
    }

    /**
     * 한 과목의 문제.
     *
     * @param subject   과목 주소
     * @param name      시험의 과목 이름. 과목 주소의 이름과 같으면 비운다
     * @param questions 문제 목록. 다른 과목의 개념은 {@code 과목/개념} 으로 적는다
     */
    public record Section(String subject, String name, List<ContentQuestion> questions) {

        /**
         * 필수 값을 검사한다.
         */
        public Section {
            Objects.requireNonNull(subject, "subject");
            questions = List.copyOf(Objects.requireNonNull(questions, "questions"));
        }
    }
}