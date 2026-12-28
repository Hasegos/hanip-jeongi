package io.hasegos.hanipjeongi.controller;

import io.hasegos.hanipjeongi.common.interceptor.VisitorCookieInterceptor;
import io.hasegos.hanipjeongi.dto.AnswerRequest;
import io.hasegos.hanipjeongi.dto.AnswerResult;
import io.hasegos.hanipjeongi.service.AnswerService;
import io.hasegos.hanipjeongi.service.DbGuard;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * 문제 답 기록 API.
 */
@RestController
@RequiredArgsConstructor
public class AnswerController {

    private final AnswerService answerService;
    private final DbGuard dbGuard;

    /**
     * 고른 답을 기록하고 전체 풀이 현황을 돌려준다. DB 를 쓸 수 없으면 기록하지 않고 빈 현황을 돌려준다.
     *
     * @param id        문제 id
     * @param request   고른 답
     * @param visitorId 방문자 ID
     * @return 풀이 현황
     */
    @PostMapping("/api/question/{id}/answer")
    public AnswerResult answer(@PathVariable String id, @RequestBody AnswerRequest request,
                               @RequestAttribute(VisitorCookieInterceptor.REQUEST_ATTR) String visitorId) {
        return dbGuard.call(() -> answerService.answer(id, request.pick(), visitorId), new AnswerResult(null, null));
    }
}