package io.hasegos.hanipjeongi.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 문제풀이 화면 컨트롤러. 문제는 화면이 API 로 받는다.
 */
@Controller
public class QuizController {

    /**
     * 문제풀이 화면을 보여 준다.
     *
     * @return 뷰 이름
     */
    @GetMapping("/quiz/")
    public String quiz() {
        return "quiz";
    }
}