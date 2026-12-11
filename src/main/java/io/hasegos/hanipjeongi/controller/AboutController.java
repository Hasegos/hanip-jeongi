package io.hasegos.hanipjeongi.controller;

import io.hasegos.hanipjeongi.dto.PageMeta;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 바닥글의 안내 화면(소개, 이용 가이드, 개인정보처리방침, 이용약관) 컨트롤러.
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
        return page(model, "about", "사이트 소개", "한입전기를 소개하고 문의 방법을 안내한다.");
    }

    /**
     * 이용 가이드 화면을 보여 준다.
     *
     * @param model 화면 모델
     * @return 뷰 이름
     */
    @GetMapping("/guide/")
    public String guide(Model model) {
        return page(model, "guide", "이용 가이드", "한입전기의 학습 계획, 이론, 문제풀이와 단축키를 쓰는 법.");
    }

    /**
     * 개인정보처리방침 화면을 보여 준다.
     *
     * @param model 화면 모델
     * @return 뷰 이름
     */
    @GetMapping("/privacy/")
    public String privacy(Model model) {
        return page(model, "privacy", "개인정보처리방침", "한입전기가 저장하는 정보와 보관 기간.");
    }

    /**
     * 이용약관 화면을 보여 준다.
     *
     * @param model 화면 모델
     * @return 뷰 이름
     */
    @GetMapping("/terms/")
    public String terms(Model model) {
        return page(model, "terms", "이용약관", "한입전기를 이용할 때의 조건.");
    }

    /**
     * 안내 화면 하나의 메타를 담는다. 주소와 뷰 이름이 같다.
     *
     * @param model       화면 모델
     * @param view        뷰 이름 (주소의 가운데 말)
     * @param title       사이트 이름을 뺀 제목
     * @param description 검색 결과에 보일 설명
     * @return 뷰 이름
     */
    private String page(Model model, String view, String title, String description) {
        log.info("안내 페이지 요청: {}", view);
        model.addAttribute("meta", PageMeta.of("/" + view + "/", title, description, false));
        return view;
    }
}