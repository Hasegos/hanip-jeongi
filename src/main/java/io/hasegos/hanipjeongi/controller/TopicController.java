package io.hasegos.hanipjeongi.controller;

import io.hasegos.hanipjeongi.common.interceptor.VisitorCookieInterceptor;
import io.hasegos.hanipjeongi.common.util.SubjectSlugs;
import io.hasegos.hanipjeongi.dto.ContentQuestion;
import io.hasegos.hanipjeongi.dto.ContentTopic;
import io.hasegos.hanipjeongi.service.PlanService;
import io.hasegos.hanipjeongi.service.QuizService;
import io.hasegos.hanipjeongi.service.StatService;
import io.hasegos.hanipjeongi.service.TopicService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.List;

/**
 * 개념(이론) 페이지 컨트롤러.
 */
@Slf4j
@Controller
@RequiredArgsConstructor
public class TopicController {

    private final TopicService topicService;
    private final QuizService quizService;
    private final StatService statService;
    private final PlanService planService;

    /**
     * 이론 페이지를 보여 주고 조회를 기록한다.
     *
     * @param subject   과목 주소
     * @param concept   개념 이름
     * @param visitorId 방문자 ID
     * @param userAgent User-Agent 헤더 값
     * @param model     화면 모델
     * @return 뷰 이름 (모든 개념이 같은 틀을 쓴다)
     */
    @GetMapping("/{subject:" + SubjectSlugs.PATTERN + "}/{concept:[a-z0-9\\-]+}/")
    public String topic(@PathVariable String subject, @PathVariable String concept,
                        @RequestAttribute(VisitorCookieInterceptor.REQUEST_ATTR) String visitorId,
                        @RequestHeader(value = "User-Agent", required = false) String userAgent,
                        Model model) {
        log.info("이론 페이지 요청 - subject: {}, concept: {}", subject, concept);
        ContentTopic topic = topicService.getTopic(subject, concept);
        List<ContentQuestion> questions = quizService.questions(subject, concept);
        model.addAttribute("topic", topic);
        model.addAttribute("hasFigure", topicService.hasFigure(topic));
        model.addAttribute("meta", topicService.pageMeta(topic));
        model.addAttribute("planDay", planService.findDay(subject, concept));
        model.addAttribute("questions", questions);
        model.addAttribute("viewCount", statService.recordView(subject, concept, visitorId, userAgent));
        model.addAttribute("topicLike", statService.topicLike(subject, concept, visitorId));
        model.addAttribute("questionLikes", statService.questionLikes(questions, visitorId));
        model.addAttribute("subjectName", topicService.subjectName(topic));
        List<ContentTopic> order = planService.readingOrder();
        int at = order.indexOf(topic);
        model.addAttribute("prev", at > 0 ? order.get(at - 1) : null);
        model.addAttribute("next", at >= 0 && at < order.size() - 1 ? order.get(at + 1) : null);
        return "topics/article";
    }
}