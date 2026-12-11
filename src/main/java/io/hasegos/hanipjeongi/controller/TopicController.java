package io.hasegos.hanipjeongi.controller;

import io.hasegos.hanipjeongi.common.interceptor.VisitorCookieInterceptor;
import io.hasegos.hanipjeongi.dto.ContentQuestion;
import io.hasegos.hanipjeongi.dto.ContentTopic;
import io.hasegos.hanipjeongi.service.ContentLoader;
import io.hasegos.hanipjeongi.service.QuizService;
import io.hasegos.hanipjeongi.service.SitemapService;
import io.hasegos.hanipjeongi.service.StatService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.List;

/**
 * 개념(이론) 페이지 컨트롤러.
 */
@Controller
@RequiredArgsConstructor
public class TopicController {

    private final QuizService quizService;
    private final StatService statService;
    private final ContentLoader contentLoader;
    private final SitemapService sitemapService;

    /**
     * 변압기 원리 이론 페이지를 보여 주고 조회를 기록한다.
     *
     * @param visitorId 방문자 ID
     * @param userAgent User-Agent 헤더 값
     * @param model     화면 모델
     * @return 뷰 이름
     */
    @GetMapping("/machines/transformer/")
    public String transformer(@RequestAttribute(VisitorCookieInterceptor.REQUEST_ATTR) String visitorId,
                              @RequestHeader(value = "User-Agent", required = false) String userAgent,
                              Model model) {
        List<ContentQuestion> questions = quizService.questions("machines", "transformer");
        ContentTopic topic = contentLoader.topic("machines", "transformer").orElseThrow();
        model.addAttribute("topic", topic);
        model.addAttribute("jsonLd", sitemapService.jsonLd(topic));
        model.addAttribute("questions", questions);
        model.addAttribute("viewCount", statService.recordView("machines", "transformer", visitorId, userAgent));
        model.addAttribute("topicLike", statService.topicLike("machines", "transformer", visitorId));
        model.addAttribute("questionLikes", statService.questionLikes(questions, visitorId));
        return "topics/machines/transformer";
    }
}