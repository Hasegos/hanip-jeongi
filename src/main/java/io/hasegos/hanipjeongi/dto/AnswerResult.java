package io.hasegos.hanipjeongi.dto;

/**
 * 문제의 전체 풀이 현황. 푼 사람이 적으면 두 값 모두 비운다.
 *
 * @param solved 푼 사람 수
 * @param rate   정답률(%)
 */
public record AnswerResult(Long solved, Integer rate) {
}