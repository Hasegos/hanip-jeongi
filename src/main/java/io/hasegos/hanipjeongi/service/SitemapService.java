package io.hasegos.hanipjeongi.service;

import io.hasegos.hanipjeongi.common.util.SiteUrls;
import io.hasegos.hanipjeongi.dto.ContentTopic;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 사이트맵 생성에 필요한 로직을 처리하는 서비스.
 */
@Service
@RequiredArgsConstructor
public class SitemapService {

    private final ContentLoader contentLoader;

    /**
     * 홈, 소개 · 이용 가이드 · 개인정보처리방침 · 이용약관, 이론 첫 화면, 이론이 있는 과목, 이론 페이지를 담은 sitemap.xml 본문을 만든다. 이론 페이지만 {@code lastmod} 를 갖는다.
     *
     * @return XML 형식의 사이트맵 문자열
     */
    public String buildXml() {
        StringBuilder xml = new StringBuilder("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"
                + "<urlset xmlns=\"http://www.sitemaps.org/schemas/sitemap/0.9\">\n");
        List<String> paths = new ArrayList<>(List.of("/", "/about/", "/guide/", "/privacy/", "/terms/", "/theory/"));
        contentLoader.topics().stream()
                .map(topic -> "/" + topic.subject() + "/")
                .distinct()
                .forEach(paths::add);
        for (String path : paths) {
            xml.append("  <url><loc>").append(SiteUrls.BASE).append(path).append("</loc></url>\n");
        }
        for (ContentTopic topic : contentLoader.topics()) {
            xml.append("  <url><loc>").append(SiteUrls.BASE).append(topic.path()).append("</loc><lastmod>")
                    .append(topic.updatedOn()).append("</lastmod></url>\n");
        }
        return xml.append("</urlset>").toString();
    }
}