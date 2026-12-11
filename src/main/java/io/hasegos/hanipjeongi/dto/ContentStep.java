package io.hasegos.hanipjeongi.dto;

import java.util.Objects;

/**
 * 풀이 한 단계. 글과 그때 그림에 보일 값을 함께 둔다.
 *
 * @param title 단계 제목
 * @param body  단계 설명
 * @param v1    1차 전압 표시
 * @param v2    2차 전압 표시
 * @param flux  자속 선의 진하기 (0 ~ 1)
 * @param n1    1차 감은 수 표시
 * @param n2    2차 감은 수 표시
 * @param keys  계산기 키 순서 (공백 구분)
 */
public record ContentStep(String title, String body, String v1, String v2, Double flux, String n1, String n2,
                          String keys) {

    /**
     * 필수 값을 검사하고 빠진 값을 기본값으로 채운다.
     *
     * @throws IllegalArgumentException 자속 값이 0 ~ 1 을 벗어날 때
     */
    public ContentStep {
        Objects.requireNonNull(title, "step.title");
        Objects.requireNonNull(body, "step.body");
        v1 = Objects.requireNonNullElse(v1, "");
        v2 = Objects.requireNonNullElse(v2, "");
        flux = Objects.requireNonNullElse(flux, 0.0);
        n1 = Objects.requireNonNullElse(n1, "");
        n2 = Objects.requireNonNullElse(n2, "");
        keys = Objects.requireNonNullElse(keys, "");
        if (flux < 0 || flux > 1) {
            throw new IllegalArgumentException("flux 는 0 ~ 1 이다: " + flux);
        }
    }
}