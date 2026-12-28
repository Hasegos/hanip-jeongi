package io.hasegos.hanipjeongi.service;

import io.hasegos.hanipjeongi.common.util.BreadcrumbLd;
import io.hasegos.hanipjeongi.common.util.SiteNav;
import io.hasegos.hanipjeongi.common.util.SiteUrls;
import io.hasegos.hanipjeongi.dto.ContentTopic;
import io.hasegos.hanipjeongi.dto.NavLink;
import io.hasegos.hanipjeongi.dto.PageMeta;
import io.hasegos.hanipjeongi.dto.SubjectView;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

/**
 * 과목 목록과 과목별 이론 목록을 만드는 서비스.
 */
@Service
@RequiredArgsConstructor
public class SubjectService {

    private static final Map<String, String> INTROS = Map.of(
            "/electromagnetics/", "전기자기학은 전하와 전류가 만드는 전계와 자계를 다루는 과목이에요. "
                    + "정전계, 유전체, 자계, 전자유도, 전자파 순서로 이어져요. 산업기사와 기사 필기에서 20문항이고, 기능사에서는 전기이론에 섞여 나와요.",
            "/power/", "전력공학은 전기를 만들고, 보내고, 나누는 과정을 다루는 과목이에요. "
                    + "송전선로, 고장 계산과 보호, 배전, 발전소로 나뉘어요. 산업기사와 기사 필기에서 20문항이 나와요.",
            "/machines/", "전기기기는 직류기, 변압기, 유도기, 동기기, 정류기의 원리와 특성을 다루는 과목이에요. "
                    + "산업기사와 기사 필기에서 20문항이고, 기능사 필기에도 전기기기 과목이 있어요.",
            "/circuits/", "회로이론은 저항, 코일, 콘덴서로 된 회로의 전압과 전류를 구하는 과목이에요. "
                    + "직류와 교류, 3상, 과도현상으로 이어져요. 산업기사는 20문항, 기사는 제어공학과 합쳐 20문항이고, 기능사 전기이론의 바탕이에요.",
            "/regulations/", "전기설비기술기준은 전기설비를 안전하게 시설하는 기준을 다루는 과목이에요. "
                    + "한국전기설비규정(KEC)의 전압 구분, 접지, 전선로, 옥내배선 숫자를 물어요. 산업기사와 기사 필기에서 20문항이고, 기능사에서는 전기설비 과목에 섞여 나와요.",
            "/control/", "제어공학은 출력을 원하는 값으로 맞추는 제어계를 다루는 과목이에요. "
                    + "전달함수, 블록선도, 안정도, 근궤적, 상태공간으로 이어져요. 세 자격증 가운데 기사 필기에만 있고, 회로이론과 합쳐 20문항이 나와요.",
            "/installation/", "전기설비는 전선 접속, 배선 공사, 분전반, 인입선, 조명처럼 현장에서 하는 공사를 다루는 과목이에요. "
                    + "기능사 필기에서 전기이론, 전기기기와 함께 나와요. 공구 이름과 시설 기준 숫자를 많이 물어요.");

    private final ContentLoader contentLoader;
    private final PlanService planService;
    private final SiteUrls siteUrls;

    /**
     * 모든 과목을 장별 이론 페이지와 함께 돌려준다.
     *
     * @return 과목 목록
     */
    public List<SubjectView> getSubjects() {
        return SiteNav.SUBJECTS.stream().map(link -> getSubject(link.href())).toList();
    }

    /**
     * 과목 하나를 번호, 이름, 소개, 장별 이론 페이지와 함께 돌려준다.
     *
     * @param path 과목 주소
     * @return 과목
     */
    public SubjectView getSubject(String path) {
        int no = SiteNav.SUBJECTS.stream().map(NavLink::href).toList().indexOf(path) + 1;
        return new SubjectView(no, getName(path), path, INTROS.get(path), getChapters(path));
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
     * 과목 주소와 이론 주소마다 드는 자격증을 돌려준다.
     *
     * @return 주소와, 공백으로 나눈 자격증 키
     */
    public Map<String, String> certs() {
        Map<String, Set<String>> certs = new HashMap<>();
        for (ContentTopic topic : contentLoader.topics()) {
            Set<String> own = contentLoader.certs(topic);
            certs.put(topic.path(), own);
            certs.computeIfAbsent(getPath(topic.subject()), path -> new TreeSet<>()).addAll(own);
        }
        return certs.entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, entry -> String.join(" ", entry.getValue())));
    }

    /**
     * 이론 검색에 쓸 본문 글을 돌려준다.
     *
     * @return 이론 주소와 태그를 뺀 글
     */
    public Map<String, String> searchTexts() {
        return contentLoader.texts();
    }

    /**
     * 과목 화면의 head 메타를 만든다. 설명은 화면의 과목 소개와 같은 글이다.
     *
     * @param path 과목 주소
     * @return 페이지 메타
     */
    public PageMeta pageMeta(String path) {
        String name = getName(path);
        return new PageMeta(name + " 개념 정리와 문제 · " + SiteNav.SITE_NAME, INTROS.get(path), path,
                BreadcrumbLd.build(siteUrls.base(), List.of(new BreadcrumbLd.Crumb(name, path))), null,
                topicsOf(path).isEmpty());
    }

    /**
     * 과목의 이론 페이지를 계획 순서로 돌려준다.
     *
     * @param path 과목 주소
     * @return 이론 페이지 목록
     */
    private List<ContentTopic> topicsOf(String path) {
        List<ContentTopic> order = planService.readingOrder();
        return contentLoader.topics().stream()
                .filter(topic -> path.equals("/" + topic.subject() + "/"))
                .sorted(Comparator.comparingInt(order::indexOf))
                .toList();
    }
}