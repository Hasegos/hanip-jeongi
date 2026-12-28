package io.hasegos.hanipjeongi.controller;

import io.hasegos.hanipjeongi.common.util.SiteNav;
import io.hasegos.hanipjeongi.common.util.SiteUrls;
import io.hasegos.hanipjeongi.common.util.WebSiteLd;
import io.hasegos.hanipjeongi.dto.PageMeta;
import io.hasegos.hanipjeongi.service.PlanService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 홈 화면 컨트롤러.
 */
@Slf4j
@Controller
@RequiredArgsConstructor
public class HomeController {

    private final PlanService planService;
    private final SiteUrls siteUrls;

    /**
     * 홈을 보여 준다.
     *
     * @param model 화면 모델
     * @return 뷰 이름
     */
    @GetMapping("/")
    public String home(Model model) {
        log.info("홈 페이지 요청");
        model.addAttribute("meta", new PageMeta("전기기사 · 산업기사 · 기능사 필기 이론과 문제 · " + SiteNav.SITE_NAME,
                "전기기사 · 산업기사 · 기능사 필기 이론을 그림으로 읽고 유형 문제, CBT, 모의고사로 바로 풀어 볼 수 있어요.",
                "/", null, WebSiteLd.build(siteUrls.base()), false));
        model.addAttribute("plans", planService.getPlans());
        return "home";
    }
}