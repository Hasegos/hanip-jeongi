package io.hasegos.hanipjeongi.controller;

import io.hasegos.hanipjeongi.service.QuizService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 홈 화면 컨트롤러.
 */
@Controller
@RequiredArgsConstructor
public class HomeController {

    private final QuizService quizService;

    /**
     * 홈을 보여 준다.
     *
     * @param model 화면 모델
     * @return 뷰 이름
     */
    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("question", quizService.heroQuestion());
        return "home";
    }
}