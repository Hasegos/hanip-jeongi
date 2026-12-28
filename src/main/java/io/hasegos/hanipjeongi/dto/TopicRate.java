package io.hasegos.hanipjeongi.dto;

import java.util.List;
import java.util.Set;

/**
 * 이론 하나에 딸린 문제와 전체 정답률. 틀린 문제로 복습할 이론을 고를 때 쓴다.
 *
 * @param path      이론 주소
 * @param title     이론 제목
 * @param certs     이론이 드는 자격증 키
 * @param questions 유형 문제와 모의고사 문제의 id
 * @param solved    유형 문제에 남은 첫 답 수. 답이 적으면 null
 * @param rate      첫 답의 정답률(%). 답이 적으면 null
 */
public record TopicRate(String path, String title, Set<String> certs, List<String> questions,
                        Long solved, Integer rate) {
}