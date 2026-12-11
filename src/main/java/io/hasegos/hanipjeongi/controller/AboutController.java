package io.hasegos.hanipjeongi.controller;

import io.hasegos.hanipjeongi.dto.PageMeta;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 사이트 소개 · 개인정보 안내 화면 컨트롤러.
 */
@Slf4j
@Controller
public class AboutController {

    /**
     * 소개 화면을 보여 준다.
     *
     * @param model 화면 모델
     * @return 뷰 이름
     */
    @GetMapping("/about/")
    public String about(Model model) {
        log.info("소개 페이지 요청");
        model.addAttribute("meta", PageMeta.of("/about/", "사이트 소개",
                "한입전기를 소개하고 저장하는 정보와 오류 제보 방법을 안내한다.", false));
        return "about";
    }
}