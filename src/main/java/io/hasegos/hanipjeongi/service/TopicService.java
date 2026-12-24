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

/**
 * 이론 페이지를 찾고 head 메타를 만드는 서비스.
 */
@Service
@RequiredArgsConstructor
public class TopicService {

    private final ContentLoader contentLoader;

    /**
     * 이론 페이지를 찾는다.
     *
     * @param subject 과목 주소
     * @param concept 개념 이름
     * @return 이론 페이지
     * @throws NotFoundException 없을 때
     */
    public ContentTopic getTopic(String subject, String concept) {
        return contentLoader.topic(subject, concept)
                .orElseThrow(() -> new NotFoundException("없는 개념입니다: " + subject + "/" + concept));
    }

    /**
     * 2.5D 그림이 있는 이론 페이지만 돌려준다.
     *
     * @return 과목 · 개념 순의 목록
     */
    public List<ContentTopic> getFigureTopics() {
        return contentLoader.topics().stream()
                .filter(topic -> contentLoader.hasFigure(topic.subject(), topic.concept()))
                .toList();
    }

    /**
     * 이론 페이지에 2.5D 그림이 있는지 본다.
     *
     * @param topic 대상 이론 페이지
     * @return 그림이 있으면 true
     */
    public boolean hasFigure(ContentTopic topic) {
        return contentLoader.hasFigure(topic.subject(), topic.concept());
    }

    /**
     * 이론 페이지가 드는 자격증을 돌려준다.
     *
     * @param topic 대상 이론 페이지
     * @return 자격증 키
     */
    public Set<String> certs(ContentTopic topic) {
        return contentLoader.certs(topic);
    }

    /**
     * 이론 페이지가 속한 과목의 이름을 돌려준다.
     *
     * @param topic 대상 이론 페이지
     * @return 과목 이름
     */
    public String subjectName(ContentTopic topic) {
        return SiteNav.SUBJECTS.stream()
                .filter(link -> link.href().equals("/" + topic.subject() + "/"))
                .map(NavLink::label)
                .findFirst()
                .orElseThrow();
    }

    /**
     * 이론 페이지의 head 메타를 만든다.
     *
     * @param topic 대상 이론 페이지
     * @return 정식 주소 · 이동 경로 · 학습 자료 JSON-LD 를 담은 메타
     */
    public PageMeta pageMeta(ContentTopic topic) {
        String subjectPath = "/" + topic.subject() + "/";
        String subjectName = subjectName(topic);
        String canonicalUrl = SiteUrls.BASE + topic.path();
        Map<String, Object> breadcrumbLd = BreadcrumbLd.build(List.of(
                new BreadcrumbLd.Crumb(subjectName, SiteUrls.BASE + subjectPath),
                new BreadcrumbLd.Crumb(topic.title(), canonicalUrl)));
        return new PageMeta(topic.title() + " 이론과 문제 · " + SiteNav.SITE_NAME, topic.metaDescription(), canonicalUrl,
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