package io.hasegos.hanipjeongi.controller;

import io.hasegos.hanipjeongi.common.util.SiteNav;
import io.hasegos.hanipjeongi.dto.SoonPage;
import jakarta.servlet.http.HttpServletRequest;
import io.hasegos.hanipjeongi.dto.PageMeta;
import io.hasegos.hanipjeongi.service.TopicService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.HandlerMapping;

/**
 * 아직 없는 화면을 "준비 중" 으로 보여 주는 컨트롤러. 과목 화면은 이론 페이지가 있으면 목록을 보여 준다.
 */
@Slf4j
@Controller
@RequiredArgsConstructor
public class SoonController {

    private final TopicService topicService;

    /**
     * "준비 중" 화면을 보여 준다. 주소를 늘리면 {@link SiteNav#SOON_PAGES} 에도 더한다.
     *
     * @param request 현재 HTTP 요청. 맞은 매핑 주소를 읽는다 (인코딩 · context path 와 무관하다)
     * @param model   화면 모델
     * @return 뷰 이름
     */
    @GetMapping({"/plan/", "/mock/1/", "/electromagnetics/", "/power/", "/machines/",
            "/circuits/", "/regulations/"})
    public String soon(HttpServletRequest request, Model model) {
        String path = (String) request.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE);
        log.info("준비 중 페이지 요청 - path: {}", path);
        SoonPage page = SiteNav.SOON_PAGES.get(path);
        model.addAttribute("page", page);
        model.addAttribute("topics", topicService.getPublishedTopics(path));
        model.addAttribute("meta", PageMeta.of(path, page.title(), null, true));
        return "soon";
    }
}