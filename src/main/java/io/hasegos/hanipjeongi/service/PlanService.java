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
import java.util.stream.Collectors;

/**
 * 학습 계획을 화면에 낼 값으로 만드는 서비스. 지금은 산업기사 계획만 있다.
 */
@Service
@RequiredArgsConstructor
public class PlanService {

    private static final String CERT = "industrial";

    private final ContentLoader contentLoader;

    /**
     * 계획을 주차별로 묶어 돌려준다.
     *
     * @return 주차와 그 주의 Day
     */
    public Map<Integer, List<PlanDayView>> getWeeks() {
        return contentLoader.plan(CERT).days().stream()
                .map(this::view)
                .collect(Collectors.groupingBy(view -> view.day().week(), LinkedHashMap::new, Collectors.toList()));
    }

    /**
     * 계획의 전체 날 수를 돌려준다.
     *
     * @return Day 개수
     */
    public int dayCount() {
        return contentLoader.plan(CERT).days().size();
    }

    /**
     * 계획에 나오는 순서로 이론 페이지를 돌려준다. 이전 · 다음 글을 고를 때 쓴다.
     *
     * @return 이론 페이지 목록. 계획에 없는 개념은 빠진다
     */
    public List<ContentTopic> readingOrder() {
        return contentLoader.plan(CERT).days().stream()
                .flatMap(day -> day.concepts().stream()
                        .map(concept -> contentLoader.topic(day.subject(), concept).orElseThrow()))
                .distinct()
                .toList();
    }

    /**
     * 개념을 보는 Day 를 찾는다.
     *
     * @param subject 과목 주소
     * @param concept 개념 이름
     * @return 계획의 하루. 계획에 없으면 null
     */
    public ContentPlan.Day findDay(String subject, String concept) {
        return contentLoader.plan(CERT).days().stream()
                .filter(day -> day.subject().equals(subject) && day.concepts().contains(concept))
                .findFirst()
                .orElse(null);
    }

    /**
     * 하루치 계획에 과목 이름과 이론 페이지를 붙인다.
     *
     * @param day 계획의 하루
     * @return 화면에 낼 값
     */
    private PlanDayView view(ContentPlan.Day day) {
        String name = SiteNav.SUBJECTS.stream()
                .filter(link -> link.href().equals("/" + day.subject() + "/"))
                .map(NavLink::label)
                .findFirst()
                .orElse("복습");
        return new PlanDayView(day, name, day.concepts().stream()
                .map(concept -> contentLoader.topic(day.subject(), concept).orElseThrow())
                .toList());
    }
}