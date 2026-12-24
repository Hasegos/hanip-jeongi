package io.hasegos.hanipjeongi.controller;

import io.hasegos.hanipjeongi.dto.PageMeta;
import io.hasegos.hanipjeongi.service.PlanService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 3주 계획 컨트롤러.
 */
@Slf4j
@Controller
@RequiredArgsConstructor
public class PlanController {

    private final PlanService planService;

    /**
     * 3주 계획 화면을 보여 준다.
     *
     * @param model 화면 모델
     * @return 뷰 이름
     */
    @GetMapping("/plan/")
    public String plan(Model model) {
        log.info("3주 계획 페이지 요청");
        model.addAttribute("plans", planService.getPlans());
        model.addAttribute("meta", PageMeta.of("/plan/", "전기기사 · 산업기사 · 기능사 필기 3주 계획",
                "전기기사 · 산업기사 · 기능사 필기를 3주 21일로 나눈 학습 계획. 날마다 읽을 이론과 풀 문제를 정해 뒀어요.", false));
        return "plan";
    }
}