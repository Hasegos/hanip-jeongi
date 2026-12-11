package io.hasegos.hanipjeongi.service;

import io.hasegos.hanipjeongi.common.util.SiteNav;
import io.hasegos.hanipjeongi.dto.ContentTopic;
import io.hasegos.hanipjeongi.dto.NavLink;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 검색 엔진에 내는 값(절대 주소, sitemap, robots, JSON-LD)을 만든다.
 */
@Service
public class SitemapService {

    private final ContentLoader contentLoader;
    private final String siteUrl;

    /**
     * 사이트 주소 끝의 {@code /} 는 떼고 둔다.
     *
     * @param contentLoader 콘텐츠
     * @param siteUrl       사이트 주소 (설정 {@code app.site-url})
     */
    public SitemapService(ContentLoader contentLoader, @Value("${app.site-url}") String siteUrl) {
        this.contentLoader = contentLoader;
        this.siteUrl = siteUrl.replaceAll("/+$", "");
    }

    /**
     * 경로를 절대 주소로 바꾼다.
     *
     * @param path {@code /} 로 시작하는 경로
     * @return 절대 주소
     */
    public String url(String path) {
        return siteUrl + path;
    }

    /**
     * 색인할 화면의 sitemap 을 만든다. 이론 페이지만 {@code lastmod} 를 갖는다.
     *
     * @return sitemap XML
     */
    public String sitemap() {
        StringBuilder xml = new StringBuilder("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"
                + "<urlset xmlns=\"http://www.sitemaps.org/schemas/sitemap/0.9\">\n");
        for (String path : List.of("/", "/about/")) {
            xml.append("  <url><loc>").append(url(path)).append("</loc></url>\n");
        }
        for (ContentTopic topic : contentLoader.topics()) {
            xml.append("  <url><loc>").append(url(topic.path())).append("</loc><lastmod>")
                    .append(topic.updatedOn()).append("</lastmod></url>\n");
        }
        return xml.append("</urlset>").toString();
    }

    /**
     * robots.txt 를 만든다.
     *
     * @return robots.txt 본문
     */
    public String robots() {
        return "User-agent: *\nAllow: /\nDisallow: /actuator/\nSitemap: " + url("/sitemap.xml") + "\n";
    }

    /**
     * 이론 페이지의 JSON-LD(이동 경로, 학습 자료)를 만든다.
     *
     * @param topic 이론 페이지 메타
     * @return JSON 으로 직렬화할 값
     */
    public Map<String, Object> jsonLd(ContentTopic topic) {
        String subjectPath = "/" + topic.subject() + "/";
        String subjectName = SiteNav.SUBJECTS.stream()
                .filter(link -> link.href().equals(subjectPath))
                .map(NavLink::label)
                .findFirst()
                .orElseThrow();

        Map<String, Object> breadcrumb = new LinkedHashMap<>();
        breadcrumb.put("@type", "BreadcrumbList");
        breadcrumb.put("itemListElement", List.of(
                crumb(1, "홈", "/"),
                crumb(2, subjectName, subjectPath),
                crumb(3, topic.title(), topic.path())));

        Map<String, Object> resource = new LinkedHashMap<>();
        resource.put("@type", "LearningResource");
        resource.put("name", topic.title());
        resource.put("description", topic.description());
        resource.put("url", url(topic.path()));
        resource.put("inLanguage", "ko");
        resource.put("dateModified", topic.updatedOn().toString());

        Map<String, Object> ld = new LinkedHashMap<>();
        ld.put("@context", "https://schema.org");
        ld.put("@graph", List.of(breadcrumb, resource));
        return ld;
    }

    /**
     * 이동 경로의 한 칸을 만든다.
     *
     * @param position 순서 (1부터)
     * @param name     이름
     * @param path     경로
     * @return JSON-LD ListItem
     */
    private Map<String, Object> crumb(int position, String name, String path) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("@type", "ListItem");
        item.put("position", position);
        item.put("name", name);
        item.put("item", url(path));
        return item;
    }
}
