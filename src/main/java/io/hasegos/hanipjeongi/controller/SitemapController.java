package io.hasegos.hanipjeongi.controller;

import io.hasegos.hanipjeongi.service.SitemapService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * sitemap.xml 과 robots.txt 컨트롤러.
 */
@RestController
@RequiredArgsConstructor
public class SitemapController {

    private final SitemapService sitemapService;

    /**
     * sitemap 을 돌려준다.
     *
     * @return sitemap XML
     */
    @GetMapping(value = "/sitemap.xml", produces = MediaType.APPLICATION_XML_VALUE)
    public String sitemap() {
        return sitemapService.sitemap();
    }

    /**
     * robots.txt 를 돌려준다.
     *
     * @return robots.txt 본문
     */
    @GetMapping(value = "/robots.txt", produces = "text/plain;charset=UTF-8")
    public String robots() {
        return sitemapService.robots();
    }
}
