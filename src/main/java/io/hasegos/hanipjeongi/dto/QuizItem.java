package io.hasegos.hanipjeongi.dto;

/**
 * 문제풀이 화면에 낼 문제 하나.
 *
 * @param subject  과목 주소
 * @param concept  개념 이름
 * @param question 문제
 * @param like     이 방문자의 추천 상태. DB 를 쓸 수 없으면 null
 */
public record QuizItem(String subject, String concept, ContentQuestion question, LikeResult like) {
}