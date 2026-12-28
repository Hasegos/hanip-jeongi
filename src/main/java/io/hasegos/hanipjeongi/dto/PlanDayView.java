package io.hasegos.hanipjeongi.dto;

import java.util.List;

/**
 * 계획 화면의 Day 한 줄.
 *
 * @param day         계획의 하루
 * @param subjectName 과목 이름
 * @param topics      그날 볼 이론 페이지
 * @param tasks       그날 풀 문제 링크
 */
public record PlanDayView(ContentPlan.Day day, String subjectName, List<ContentTopic> topics,
                          List<NavLink> tasks) {
}