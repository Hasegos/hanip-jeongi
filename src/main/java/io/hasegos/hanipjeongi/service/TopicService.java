package io.hasegos.hanipjeongi.service;

import io.hasegos.hanipjeongi.common.exception.NotFoundException;
import io.hasegos.hanipjeongi.common.util.BreadcrumbLd;
import io.hasegos.hanipjeongi.common.util.SiteNav;
import io.hasegos.hanipjeongi.common.util.SiteUrls;
import io.hasegos.hanipjeongi.dto.ContentTopic;
import io.hasegos.hanipjeongi.dto.NavLink;
import io.hasegos.hanipjeongi.dto.PageMeta;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 이론 페이지를 찾고 head 메타를 만드는 서비스.
 */
@Service
@RequiredArgsConstructor
public class TopicService {

    private final ContentLoader contentLoader;

    /**
     * 공개된 이론 페이지를 찾는다.
     *
     * @param subject 과목 주소
     * @param concept 개념 이름
     * @return 이론 페이지
     * @throws NotFoundException 없거나 비공개일 때
     */
    public ContentTopic getPublishedTopic(String subject, String concept) {
        return contentLoader.topic(subject, concept)
                .orElseThrow(() -> new NotFoundException("없는 개념입니다: " + subject + "/" + concept));
    }

    /**
     * 공개된 이론 페이지를 모두 돌려준다.
     *
     * @return 과목 · 개념 순의 목록
     */
    public List<ContentTopic> getPublishedTopics() {
        return contentLoader.topics();
    }

    /**
     * 한 과목의 공개된 이론 페이지를 돌려준다.
     *
     * @param path 과목 주소 ({@code /circuits/} 꼴)
     * @return 그 과목의 목록. 과목 주소가 아니면 빈 목록
     */
    public List<ContentTopic> getPublishedTopics(String path) {
        return contentLoader.topics().stream()
                .filter(topic -> path.equals("/" + topic.subject() + "/"))
                .toList();
    }

    /**
     * 공개된 이론 페이지의 주소를 돌려준다. 화면이 비공개 페이지로 링크하지 않는 데 쓴다.
     *
     * @return 주소 모음
     */
    public Set<String> getPublishedPaths() {
        return contentLoader.topics().stream().map(ContentTopic::path).collect(Collectors.toSet());
    }

    /**
     * 이론 페이지의 head 메타를 만든다.
     *
     * @param topic 대상 이론 페이지
     * @return 정식 주소 · 이동 경로 · 학습 자료 JSON-LD 를 담은 메타
     */
    public PageMeta pageMeta(ContentTopic topic) {
        String subjectPath = "/" + topic.subject() + "/";
        String subjectName = SiteNav.SUBJECTS.stream()
                .filter(link -> link.href().equals(subjectPath))
                .map(NavLink::label)
                .findFirst()
                .orElseThrow();
        String canonicalUrl = SiteUrls.BASE + topic.path();
        Map<String, Object> breadcrumbLd = BreadcrumbLd.build(List.of(
                new BreadcrumbLd.Crumb(subjectName, SiteUrls.BASE + subjectPath),
                new BreadcrumbLd.Crumb(topic.title(), canonicalUrl)));
        return new PageMeta(topic.title() + " · " + SiteNav.SITE_NAME, topic.metaDescription(), canonicalUrl,
                breadcrumbLd, buildLdJson(topic, canonicalUrl), false);
    }

    /**
     * 이론 페이지의 학습 자료(LearningResource) JSON-LD 를 만든다.
     *
     * @param topic        대상 이론 페이지
     * @param canonicalUrl 정식 주소
     * @return JSON-LD 로 직렬화할 맵
     */
    private Map<String, Object> buildLdJson(ContentTopic topic, String canonicalUrl) {
        Map<String, Object> resource = new LinkedHashMap<>();
        resource.put("@context", "https://schema.org");
        resource.put("@type", "LearningResource");
        resource.put("name", topic.title());
        resource.put("description", topic.metaDescription());
        resource.put("url", canonicalUrl);
        resource.put("inLanguage", "ko");
        resource.put("dateModified", topic.updatedOn().toString());
        return resource;
    }
}