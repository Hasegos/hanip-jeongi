package io.hasegos.hanipjeongi.service;

import io.hasegos.hanipjeongi.common.util.SiteNav;
import io.hasegos.hanipjeongi.dto.ContentPlan;
import io.hasegos.hanipjeongi.dto.ContentTopic;
import io.hasegos.hanipjeongi.dto.NavLink;
import io.hasegos.hanipjeongi.dto.PlanDayView;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 학습 계획을 화면에 낼 값으로 만드는 서비스.
 */
@Service
@RequiredArgsConstructor
public class PlanService {

    private static final List<String> CERTS = List.of("industrial", "engineer", "craftsman");

    private final ContentLoader contentLoader;

    /**
     * 자격증마다 계획을 주차별로 묶어 돌려준다.
     *
     * @return 자격증 키와, 주차 번호별 Day 목록
     */
    public Map<String, Map<Integer, List<PlanDayView>>> getPlans() {
        Map<String, Map<Integer, List<PlanDayView>>> plans = new LinkedHashMap<>();
        for (ContentPlan plan : plans()) {
            plans.put(plan.cert(), plan.days().stream()
                    .map(day -> view(plan.cert(), day))
                    .collect(Collectors.groupingBy(view -> view.day().week(), LinkedHashMap::new, Collectors.toList())));
        }
        return plans;
    }

    /**
     * 이론 페이지를 계획에서 읽는 순서로 돌려준다. 산업기사 계획이 먼저이고, 다른 계획에만 있는 글이 뒤에 온다.
     *
     * @return 겹치지 않는 이론 페이지 목록
     */
    public List<ContentTopic> readingOrder() {
        return plans().stream().flatMap(this::topics).distinct().toList();
    }

    /**
     * 계획에서 이 글의 앞이나 뒤에 읽는 글을 자격증마다 찾는다.
     *
     * @param topic 이론 페이지
     * @param step  앞 글이면 -1, 다음 글이면 1
     * @return 자격증 키와 이론 페이지. 계획에 이 글이 없거나 더 읽을 글이 없는 자격증은 빠진다
     */
    public Map<String, ContentTopic> neighbors(ContentTopic topic, int step) {
        Map<String, ContentTopic> found = new LinkedHashMap<>();
        for (ContentPlan plan : plans()) {
            List<ContentTopic> order = topics(plan).distinct().toList();
            int at = order.indexOf(topic);
            if (at >= 0 && at + step >= 0 && at + step < order.size()) {
                found.put(plan.cert(), order.get(at + step));
            }
        }
        return found;
    }

    /**
     * 이론 페이지를 읽는 Day 를 자격증마다 찾는다.
     *
     * @param topic 이론 페이지
     * @return 자격증 키와 Day. 계획에 없는 자격증은 빠진다
     */
    public Map<String, ContentPlan.Day> findDays(ContentTopic topic) {
        String key = ContentTopic.key(topic.subject(), topic.concept());
        Map<String, ContentPlan.Day> days = new LinkedHashMap<>();
        for (ContentPlan plan : plans()) {
            plan.days().stream()
                    .filter(day -> day.concepts().stream()
                            .anyMatch(concept -> key.equals(ContentTopic.key(day.subject(), concept))))
                    .findFirst()
                    .ifPresent(day -> days.put(plan.cert(), day));
        }
        return days;
    }

    /**
     * 콘텐츠가 있는 계획을 돌려준다.
     *
     * @return 계획 목록
     */
    private List<ContentPlan> plans() {
        return CERTS.stream().map(contentLoader::plan).flatMap(Optional::stream).toList();
    }

    /**
     * 계획 하나의 이론 페이지를 읽는 순서로 돌려준다.
     *
     * @param plan 계획
     * @return 이론 페이지
     */
    private Stream<ContentTopic> topics(ContentPlan plan) {
        return plan.days().stream()
                .flatMap(day -> day.concepts().stream()
                        .map(concept -> contentLoader.topic(day.subject(), concept).orElseThrow()));
    }

    /**
     * 하루치 계획에 과목 이름과 이론 페이지를 붙인다.
     *
     * @param cert 자격증 키
     * @param day  계획의 하루
     * @return 화면에 낼 값
     */
    private PlanDayView view(String cert, ContentPlan.Day day) {
        String name = subjectName(day.subject()).orElse("복습");
        return new PlanDayView(day, name, day.concepts().stream()
                .map(concept -> contentLoader.topic(day.subject(), concept).orElseThrow())
                .toList(), day.tasks().stream().map(task -> taskLink(cert, task)).toList());
    }

    /**
     * 그날 풀 것을 링크로 바꾼다. 기능사의 회로이론은 문제풀이에서 전기이론으로 묶인다.
     *
     * @param cert 자격증 키
     * @param task 계획 파일에 적은 값
     * @return 문제풀이나 모의고사로 가는 링크
     */
    private NavLink taskLink(String cert, String task) {
        if (task.startsWith("mock-")) {
            int n = Integer.parseInt(task.substring("mock-".length()));
            return new NavLink("모의고사 " + n % 100 + "회", "/mock/" + n + "/");
        }
        if (task.startsWith("cbt-")) {
            String name = cert.equals("craftsman") && task.equals("cbt-circuits") ? "전기이론"
                    : subjectName(task.substring("cbt-".length())).orElseThrow();
            return new NavLink(name + " CBT", "/quiz/#" + task);
        }
        return task.equals("wrong") ? new NavLink("틀린 문제 풀기", "/quiz/#wrong")
                : new NavLink("과목별 CBT", "/quiz/");
    }

    /**
     * 과목 주소의 이름을 찾는다.
     *
     * @param subject 과목 주소
     * @return 과목 이름
     */
    private Optional<String> subjectName(String subject) {
        return SiteNav.SUBJECTS.stream()
                .filter(link -> link.href().equals("/" + subject + "/"))
                .map(NavLink::label)
                .findFirst();
    }
}