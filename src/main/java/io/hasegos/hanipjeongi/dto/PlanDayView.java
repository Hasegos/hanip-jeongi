package io.hasegos.hanipjeongi.dto;

import java.util.List;

/**
 * 8주 계획 화면의 Day 한 줄.
 *
 * @param day         계획의 하루
 * @param subjectName 과목 이름
 * @param topics      그날 볼 이론 페이지
 */
public record PlanDayView(ContentPlan.Day day, String subjectName, List<ContentTopic> topics) {
}
