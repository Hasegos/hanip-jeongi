package io.hasegos.hanipjeongi.dto;

import java.util.List;
import java.util.Map;

/**
 * 자격증 소개 화면에 낼 값.
 *
 * @param cert      자격증 키
 * @param name      시험 이름 (전기기능사 꼴)
 * @param questions 전체 문항 수
 * @param minutes   시험 시간(분)
 * @param mocks     풀 수 있는 모의고사 회차 수
 * @param cutoff    과목 과락이 있는지
 * @param sections  시험 과목. 시험에 나오는 순서다
 * @param weeks     주차 번호별 Day 목록
 * @param figure    첫 화면에 그림을 낼 이론 페이지
 */
public record ExamView(String cert, String name, int questions, int minutes, int mocks, boolean cutoff,
                       List<Section> sections, Map<Integer, List<PlanDayView>> weeks, ContentTopic figure) {

    /**
     * 시험 과목 하나.
     *
     * @param name      시험의 과목 이름
     * @param questions 문항 수
     * @param topics    이 과목에 드는 이론 페이지
     */
    public record Section(String name, int questions, List<ContentTopic> topics) {
    }
}