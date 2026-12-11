package io.hasegos.hanipjeongi.controller;

import io.hasegos.hanipjeongi.dto.PageMeta;
import io.hasegos.hanipjeongi.service.TopicService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 문제풀이 화면 컨트롤러. 문제는 화면이 API 로 받는다.
 */
@Slf4j
@Controller
@RequiredArgsConstructor
public class QuizController {

    private final TopicService topicService;

    /**
     * 문제풀이 화면을 보여 준다.
     *
     * @param model 화면 모델
     * @return 뷰 이름
     */
    @GetMapping("/quiz/")
    public String quiz(Model model) {
        log.info("문제풀이 페이지 요청");
        model.addAttribute("topics", topicService.getPublishedTopics());
        model.addAttribute("meta", PageMeta.of("/quiz/", "문제풀이", null, true));
        return "quiz";
    }
}