package io.hasegos.hanipjeongi.service;

import io.hasegos.hanipjeongi.common.util.BreadcrumbLd;
import io.hasegos.hanipjeongi.common.util.SiteNav;
import io.hasegos.hanipjeongi.common.util.SiteUrls;
import io.hasegos.hanipjeongi.dto.ContentMock;
import io.hasegos.hanipjeongi.dto.ContentTopic;
import io.hasegos.hanipjeongi.dto.ExamView;
import io.hasegos.hanipjeongi.dto.NavLink;
import io.hasegos.hanipjeongi.dto.PageMeta;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 자격증 소개 화면에 낼 값을 만드는 서비스. 시험 구성은 모의고사, 일정은 학습 계획에서 가져온다.
 */
@Service
@RequiredArgsConstructor
public class ExamService {

    private static final Map<String, String> FIGURES = Map.of(
            "craftsman", "circuits/ohm-kirchhoff",
            "industrial", "machines/induction-motor",
            "engineer", "control/block-diagram");

    private final ContentLoader contentLoader;
    private final PlanService planService;
    private final MockService mockService;
    private final SiteUrls siteUrls;

    /**
     * 자격증 하나의 시험 구성, 과목별 이론, 계획을 모은다.
     *
     * @param cert 자격증 키
     * @return 화면에 낼 값
     */
    public ExamView getExam(String cert) {
        List<ContentMock> mocks = mockService.mocks().stream().filter(mock -> mock.cert().equals(cert)).toList();
        ContentMock mock = mocks.getFirst();
        Map<String, List<ContentTopic>> topics = planService.readingOrder().stream()
                .filter(topic -> contentLoader.certs(topic).contains(cert))
                .collect(Collectors.groupingBy(topic -> sectionOf(mock, topic.subject())));
        List<ExamView.Section> sections = mock.sections().stream()
                .map(section -> new ExamView.Section(name(section), section.questions().size(),
                        topics.getOrDefault(section.subject(), List.of())))
                .toList();
        String[] figure = FIGURES.get(cert).split("/");
        return new ExamView(cert, "전기" + SiteNav.CERTS.get(cert), mock.questionCount(), mock.minutes(), mocks.size(),
                !cert.equals("craftsman"), sections, planService.getPlans().get(cert),
                contentLoader.topic(figure[0], figure[1]).orElseThrow());
    }

    /**
     * 자격증 소개 화면의 head 메타를 만든다.
     *
     * @param exam 화면에 낼 값
     * @return 정식 주소와 이동 경로를 담은 메타
     */
    public PageMeta pageMeta(ExamView exam) {
        String path = "/exam/" + exam.cert() + "/";
        String subjects = exam.sections().stream().map(ExamView.Section::name).collect(Collectors.joining(", "));
        return new PageMeta(exam.name() + " 필기 2027년 일정 · 과목 · 3주 계획 · " + SiteNav.SITE_NAME,
                exam.name() + " 필기는 " + subjects + " " + exam.questions() + "문항을 " + exam.minutes()
                        + "분에 풀어요. 2027년 시험 일정, 과목별 이론, 3주 계획, 무료 CBT와 모의고사를 모았어요.",
                path, BreadcrumbLd.build(siteUrls.base(), List.of(new BreadcrumbLd.Crumb(exam.name() + " 필기", path))),
                null, false);
    }

    /**
     * 이론의 과목이 시험의 어느 과목에 드는지 찾는다. 시험에 따로 없으면 전기이론 쪽은 회로이론, 나머지는 전기설비로 묶는다.
     *
     * @param mock    시험 구성을 담은 모의고사
     * @param subject 이론의 과목 주소
     * @return 시험 과목의 과목 주소
     */
    private static String sectionOf(ContentMock mock, String subject) {
        if (mock.sections().stream().anyMatch(section -> section.subject().equals(subject))) {
            return subject;
        }
        return List.of("electromagnetics", "control").contains(subject) ? "circuits" : "installation";
    }

    /**
     * 시험 과목의 이름을 돌려준다.
     *
     * @param section 모의고사의 과목
     * @return 시험 이름이 따로 없으면 사이트의 과목 이름
     */
    private static String name(ContentMock.Section section) {
        return section.name() != null ? section.name() : SiteNav.SUBJECTS.stream()
                .filter(link -> link.href().equals("/" + section.subject() + "/"))
                .map(NavLink::label)
                .findFirst()
                .orElseThrow();
    }
}