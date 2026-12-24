package io.hasegos.hanipjeongi.service;

import io.hasegos.hanipjeongi.common.util.SiteNav;
import io.hasegos.hanipjeongi.dto.ContentPlan;
import io.hasegos.hanipjeongi.dto.ContentTopic;
import io.hasegos.hanipjeongi.dto.NavLink;
import io.hasegos.hanipjeongi.dto.PageMeta;
import io.hasegos.hanipjeongi.dto.SubjectView;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 과목 목록과 과목별 이론 목록을 만드는 서비스.
 */
@Service
@RequiredArgsConstructor
public class SubjectService {

    private final ContentLoader contentLoader;
    private final PlanService planService;

    /**
     * 다섯 과목을 장별 이론 페이지와 함께 돌려준다.
     *
     * @return 과목 목록
     */
    public List<SubjectView> getSubjects() {
        return SiteNav.SUBJECTS.stream().map(link -> getSubject(link.href())).toList();
    }

    /**
     * 과목 하나를 번호, 이름, 장별 이론 페이지와 함께 돌려준다.
     *
     * @param path 과목 주소
     * @return 과목
     */
    public SubjectView getSubject(String path) {
        int no = SiteNav.SUBJECTS.stream().map(NavLink::href).toList().indexOf(path) + 1;
        return new SubjectView(no, getName(path), path, getChapters(path));
    }

    /**
     * 과목 slug 로 과목 주소를 만든다.
     *
     * @param subject 과목 slug
     * @return {@code /과목/}
     */
    public String getPath(String subject) {
        return "/" + subject + "/";
    }

    /**
     * 과목의 이름을 돌려준다.
     *
     * @param path 과목 주소
     * @return 과목 이름
     */
    public String getName(String path) {
        return SiteNav.SUBJECTS.stream()
                .filter(link -> link.href().equals(path))
                .map(NavLink::label)
                .findFirst()
                .orElseThrow();
    }

    /**
     * 과목의 이론 페이지를 장별로 묶어 돌려준다.
     *
     * @param path 과목 주소
     * @return 장 이름과 그 장의 이론 페이지
     */
    public Map<String, List<ContentTopic>> getChapters(String path) {
        return topicsOf(path).stream()
                .collect(Collectors.groupingBy(ContentTopic::chapter, LinkedHashMap::new, Collectors.toList()));
    }

    /**
     * 과목 화면의 head 메타를 만든다.
     *
     * @param path 과목 주소
     * @return 페이지 메타
     */
    public PageMeta pageMeta(String path) {
        String name = getName(path);
        return PageMeta.of(path, name + " 개념 정리와 문제", name + " 개념을 단계 그림과 계산 순서로 정리하고 유형 문제로 확인해요.",
                topicsOf(path).isEmpty());
    }

    /**
     * 과목의 이론 페이지를 계획 순서로 돌려준다.
     *
     * @param path 과목 주소
     * @return 이론 페이지 목록
     */
    private List<ContentTopic> topicsOf(String path) {
        return contentLoader.topics().stream()
                .filter(topic -> path.equals("/" + topic.subject() + "/"))
                .sorted(Comparator.comparingInt(this::planOrder))
                .toList();
    }

    /**
     * 개념을 보는 순서를 돌려준다. Day 번호가 먼저이고, 같은 Day 안에서는 계획에 적힌 순서다.
     *
     * @param topic 이론 페이지
     * @return 순서 값. 계획에 없으면 가장 큰 수
     */
    private int planOrder(ContentTopic topic) {
        ContentPlan.Day day = planService.findDay(topic.subject(), topic.concept());
        return day == null ? Integer.MAX_VALUE : day.n() * 100 + day.concepts().indexOf(topic.concept());
    }
}