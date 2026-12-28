package io.hasegos.hanipjeongi.service;

import io.hasegos.hanipjeongi.common.util.SiteNav;
import io.hasegos.hanipjeongi.common.util.SiteUrls;
import io.hasegos.hanipjeongi.dto.ContentTopic;
import io.hasegos.hanipjeongi.dto.NavLink;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * sitemap.xml 과 robots.txt 생성에 필요한 로직을 처리하는 서비스.
 */
@Service
@RequiredArgsConstructor
public class SitemapService {

    private final ContentLoader contentLoader;
    private final SiteUrls siteUrls;

    /**
     * sitemap.xml 본문을 만든다.
     *
     * @return XML 형식의 사이트맵 문자열
     */
    public String buildXml() {
        StringBuilder xml = new StringBuilder("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"
                + "<urlset xmlns=\"http://www.sitemaps.org/schemas/sitemap/0.9\">\n");
        List<String> paths = new ArrayList<>(List.of("/", "/about/", "/guide/", "/privacy/", "/terms/", "/plan/", "/theory/", "/mock/"));
        SiteNav.EXAMS.stream().map(NavLink::href).forEach(paths::add);
        contentLoader.topics().stream()
                .map(topic -> "/" + topic.subject() + "/")
                .distinct()
                .forEach(paths::add);
        for (String path : paths) {
            xml.append("  <url><loc>").append(siteUrls.base()).append(path).append("</loc></url>\n");
        }
        for (ContentTopic topic : contentLoader.topics()) {
            xml.append("  <url><loc>").append(siteUrls.base()).append(topic.path()).append("</loc><lastmod>")
                    .append(topic.updatedOn()).append("</lastmod></url>\n");
        }
        return xml.append("</urlset>").toString();
    }

    /**
     * robots.txt 본문을 만든다.
     *
     * @return 수집 규칙과 사이트맵 주소
     */
    public String buildRobots() {
        return "User-agent: *\nAllow: /\nDisallow: /actuator/\n\nSitemap: " + siteUrls.base() + "/sitemap.xml\n";
    }
}