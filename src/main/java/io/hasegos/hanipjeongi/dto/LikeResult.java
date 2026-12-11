package io.hasegos.hanipjeongi.dto;

/**
 * 추천 상태.
 *
 * @param liked 이 방문자가 추천했는지
 * @param count 추천수
 */
public record LikeResult(boolean liked, long count) {
}