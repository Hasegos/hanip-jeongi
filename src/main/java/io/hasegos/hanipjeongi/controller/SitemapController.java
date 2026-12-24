package io.hasegos.hanipjeongi.controller;

import io.hasegos.hanipjeongi.service.SitemapService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * 사이트맵과 robots.txt 요청을 처리하는 컨트롤러. 본문은 {@link SitemapService} 가 만들고 컨트롤러는 응답만 맡는다.
 */
@Controller
@RequiredArgsConstructor
public class SitemapController {

    private final SitemapService sitemapService;

    /**
     * sitemap.xml 을 만들어 돌려준다.
     *
     * @return XML 형식의 사이트맵 문자열
     */
    @GetMapping(value = "/sitemap.xml", produces = MediaType.APPLICATION_XML_VALUE)
    @ResponseBody
    public String sitemap() {
        return sitemapService.buildXml();
    }

    /**
     * robots.txt 를 만들어 돌려준다.
     *
     * @return 수집 규칙과 사이트맵 주소
     */
    @GetMapping(value = "/robots.txt", produces = MediaType.TEXT_PLAIN_VALUE)
    @ResponseBody
    public String robots() {
        return sitemapService.buildRobots();
    }
}