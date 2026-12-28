package io.hasegos.hanipjeongi.controller;

import io.hasegos.hanipjeongi.common.interceptor.VisitorCookieInterceptor;
import io.hasegos.hanipjeongi.common.util.SubjectSlugs;
import io.hasegos.hanipjeongi.dto.ContentQuestion;
import io.hasegos.hanipjeongi.dto.ContentTopic;
import io.hasegos.hanipjeongi.service.DbGuard;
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
import java.util.Map;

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
    private final DbGuard dbGuard;

    /**
     * 이론 페이지를 보여 주고 조회를 기록한다. DB 를 쓸 수 없으면 조회수와 추천만 빼고 보여 준다.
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
        model.addAttribute("planDays", planService.findDays(topic));
        model.addAttribute("questions", questions);
        model.addAttribute("pageCerts", String.join(" ", topicService.certs(topic)));
        model.addAttribute("viewCount",
                dbGuard.call(() -> statService.recordView(subject, concept, visitorId, userAgent), 0L));
        model.addAttribute("topicLike",
                dbGuard.call(() -> statService.topicLike(subject, concept, visitorId), null));
        model.addAttribute("questionLikes",
                dbGuard.call(() -> statService.questionLikes(questions, visitorId), Map.of()));
        model.addAttribute("subjectName", topicService.subjectName(topic));
        model.addAttribute("prev", planService.neighbors(topic, -1));
        model.addAttribute("next", planService.neighbors(topic, 1));
        return "topics/article";
    }
}