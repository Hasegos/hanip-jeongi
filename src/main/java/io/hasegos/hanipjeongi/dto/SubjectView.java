package io.hasegos.hanipjeongi.dto;

/**
 * 이론 첫 화면의 과목 한 줄.
 *
 * @param name  과목 이름
 * @param path  과목 주소 ({@code /circuits/} 꼴)
 * @param count 이론 페이지 수
 */
public record SubjectView(String name, String path, int count) {
}