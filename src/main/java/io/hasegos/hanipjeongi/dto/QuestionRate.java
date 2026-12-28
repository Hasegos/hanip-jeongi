package io.hasegos.hanipjeongi.dto;

/**
 * 문제 하나의 전체 정답률.
 *
 * @param solved 푼 사람 수
 * @param rate   처음에 맞힌 사람의 비율(%)
 */
public record QuestionRate(long solved, int rate) {
}