package io.hasegos.hanipjeongi.dto;

import java.util.List;
import java.util.Objects;

/**
 * 자격증 하나의 학습 계획 ({@code content/plan/{자격증}.json}).
 *
 * @param cert 자격증 키 (파일 이름과 같아야 한다)
 * @param days Day 목록
 */
public record ContentPlan(String cert, List<Day> days) {

    /**
     * 필수 값을 검사한다.
     */
    public ContentPlan {
        Objects.requireNonNull(cert, "cert");
        days = List.copyOf(Objects.requireNonNull(days, "days"));
    }

    /**
     * 하루치 계획.
     *
     * @param n        순번 (1부터)
     * @param subject  과목 주소. 복습 · 모의고사 날은 {@code review}
     * @param title    제목
     * @param keywords 키워드
     * @param minutes  예상 시간(분)
     * @param concepts 그날 볼 이론의 개념 이름
     * @param tasks    그날 풀 것. {@code wrong}(틀린 문제), {@code cbt}, {@code cbt-과목}, {@code mock-회차}.
     *                 없으면 빈 목록
     */
    public record Day(int n, String subject, String title, String keywords, int minutes, List<String> concepts,
                      List<String> tasks) {

        /**
         * 필수 값을 검사한다.
         */
        public Day {
            Objects.requireNonNull(subject, "subject");
            Objects.requireNonNull(title, "title");
            Objects.requireNonNull(keywords, "keywords");
            concepts = List.copyOf(Objects.requireNonNull(concepts, "concepts"));
            tasks = tasks == null ? List.of() : List.copyOf(tasks);
        }

        /**
         * 몇 주차인지 돌려준다.
         *
         * @return 1부터 센 주차
         */
        public int week() {
            return (n - 1) / 7 + 1;
        }
    }
}