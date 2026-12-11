package io.hasegos.hanipjeongi.controller;

import io.hasegos.hanipjeongi.service.QuizService;
import lombok.RequiredArgsConstructor;
import io.hasegos.hanipjeongi.dto.PageMeta;
import io.hasegos.hanipjeongi.service.TopicService;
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

    private final QuizService quizService;
    private final TopicService topicService;

    /**
     * 홈을 보여 준다.
     *
     * @param model 화면 모델
     * @return 뷰 이름
     */
    @GetMapping("/")
    public String home(Model model) {
        log.info("홈 페이지 요청");
        model.addAttribute("question", quizService.heroQuestion());
        model.addAttribute("topicPaths", topicService.getPublishedPaths());
        model.addAttribute("meta", PageMeta.of("/", "전기 필기 그림 해설",
                "전기산업기사 필기에서 막힌 개념을 그림과 계산기 키 순서로 다시 푼다.", false));
        return "home";
    }
}