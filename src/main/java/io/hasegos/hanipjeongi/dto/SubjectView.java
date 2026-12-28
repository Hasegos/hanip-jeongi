package io.hasegos.hanipjeongi.dto;

import java.util.List;
import java.util.Map;

/**
 * 이론 목록의 과목 하나.
 *
 * @param no       과목 번호 (시험 과목 순서, 1부터)
 * @param name     과목 이름
 * @param path     과목 주소 ({@code /circuits/} 꼴)
 * @param intro    과목 소개
 * @param chapters 장 이름과 그 장의 이론 페이지 (계획 순서)
 */
public record SubjectView(int no, String name, String path, String intro,
                          Map<String, List<ContentTopic>> chapters) {
}