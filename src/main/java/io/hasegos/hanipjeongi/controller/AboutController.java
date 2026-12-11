package io.hasegos.hanipjeongi.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 사이트 소개 · 개인정보 안내 화면 컨트롤러.
 */
@Controller
public class AboutController {

    /**
     * 소개 화면을 보여 준다.
     *
     * @return 뷰 이름
     */
    @GetMapping("/about/")
    public String about() {
        return "about";
    }
}