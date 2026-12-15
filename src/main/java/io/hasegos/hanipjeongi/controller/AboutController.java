package io.hasegos.hanipjeongi.controller;

import io.hasegos.hanipjeongi.dto.PageMeta;
import io.hasegos.hanipjeongi.service.ContentLoader;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 바닥글의 안내 화면(소개, 이용 가이드, 개인정보처리방침, 이용약관) 컨트롤러.
 */
@Slf4j
@Controller
@RequiredArgsConstructor
public class AboutController {

    private final ContentLoader contentLoader;

    /**
     * 소개 화면을 보여 준다.
     *
     * @param model 화면 모델
     * @return 뷰 이름
     */
    @GetMapping("/about/")
    public String about(Model model) {
        model.addAttribute("topicCount", contentLoader.topics().size());
        model.addAttribute("quizCount",
                contentLoader.quizzes().stream().mapToInt(quiz -> quiz.questions().size()).sum());
        model.addAttribute("mockCount", contentLoader.mockNumbers().size());
        return page(model, "about", "사이트 소개", "한입전기가 어떤 사이트인지, 내용을 어떻게 만들고 확인하는지, 문의 방법을 알려 드려요.");
    }

    /**
     * 이용 가이드 화면을 보여 준다.
     *
     * @param model 화면 모델
     * @return 뷰 이름
     */
    @GetMapping("/guide/")
    public String guide(Model model) {
        return page(model, "guide", "이용 가이드", "학습 계획, 이론, 문제풀이, 모의고사를 쓰는 방법과 자주 묻는 질문이에요.");
    }

    /**
     * 개인정보처리방침 화면을 보여 준다.
     *
     * @param model 화면 모델
     * @return 뷰 이름
     */
    @GetMapping("/privacy/")
    public String privacy(Model model) {
        return page(model, "privacy", "개인정보처리방침", "한입전기가 저장하는 정보와 보관 기간이에요.");
    }

    /**
     * 이용약관 화면을 보여 준다.
     *
     * @param model 화면 모델
     * @return 뷰 이름
     */
    @GetMapping("/terms/")
    public String terms(Model model) {
        return page(model, "terms", "이용약관", "한입전기를 이용할 때의 조건이에요.");
    }

    /**
     * 안내 화면 하나의 메타를 담는다.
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