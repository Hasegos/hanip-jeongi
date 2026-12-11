package io.hasegos.hanipjeongi.controller;

import io.hasegos.hanipjeongi.service.QuizService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 개념(이론) 페이지 컨트롤러.
 */
@Controller
@RequiredArgsConstructor
public class TopicController {

    private final QuizService quizService;

    /**
     * 변압기 원리 이론 페이지를 보여 준다.
     *
     * @param model 화면 모델
     * @return 뷰 이름
     */
    @GetMapping("/machines/transformer/")
    public String transformer(Model model) {
        model.addAttribute("questions", quizService.questions("machines", "transformer"));
        return "topics/machines/transformer";
    }
}