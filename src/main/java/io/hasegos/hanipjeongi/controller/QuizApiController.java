package io.hasegos.hanipjeongi.controller;

import io.hasegos.hanipjeongi.common.interceptor.VisitorCookieInterceptor;
import io.hasegos.hanipjeongi.dto.QuizItem;
import io.hasegos.hanipjeongi.service.QuizService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 문제 목록 API.
 */
@RestController
@RequiredArgsConstructor
public class QuizApiController {

    private final QuizService quizService;

    /**
     * 모든 문제를 돌려준다.
     *
     * @param visitorId 방문자 ID
     * @return 문제 목록
     */
    @GetMapping("/api/quiz")
    public List<QuizItem> items(@RequestAttribute(VisitorCookieInterceptor.REQUEST_ATTR) String visitorId) {
        return quizService.items(visitorId);
    }
}