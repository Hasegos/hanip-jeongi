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
     * 다섯 과목을 이론 페이지 수와 함께 돌려준다.
     *
     * @return 과목 목록
     */
    public List<SubjectView> getSubjects() {
        return SiteNav.SUBJECTS.stream()
                .map(link -> new SubjectView(link.label(), link.href(), topicsOf(link.href()).size()))
                .toList();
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
     * 과목 화면의 head 메타를 만든다. 이론이 없는 과목은 색인에서 뺀다.
     *
     * @param path 과목 주소
     * @return 페이지 메타
     */
    public PageMeta pageMeta(String path) {
        String name = getName(path);
        return PageMeta.of(path, name + " 이론", name + " 개념을 2.5D 단계 그림과 계산 순서로 푸는 이론 목록.",
                topicsOf(path).isEmpty());
    }

    /**
     * 과목의 이론 페이지를 8주 계획 순서로 돌려준다. 계획에 없는 개념은 뒤에 둔다.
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
     * 개념을 보는 Day 번호를 돌려준다.
     *
     * @param topic 이론 페이지
     * @return Day 번호. 계획에 없으면 가장 큰 수
     */
    private int planOrder(ContentTopic topic) {
        ContentPlan.Day day = planService.findDay(topic.subject(), topic.concept());
        return day == null ? Integer.MAX_VALUE : day.n();
    }
}