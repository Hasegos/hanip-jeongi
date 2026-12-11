package io.hasegos.hanipjeongi.controller;

import io.hasegos.hanipjeongi.common.interceptor.VisitorCookieInterceptor;
import io.hasegos.hanipjeongi.dto.LikeResult;
import io.hasegos.hanipjeongi.service.StatService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RestController;

/**
 * 추천 토글 API. JSON 요청만 받아 다른 사이트의 폼 제출을 막는다.
 */
@RestController
@RequiredArgsConstructor
public class LikeController {

    private final StatService statService;

    /**
     * 이론 페이지의 추천을 켜거나 끈다.
     *
     * @param subject   과목 주소
     * @param concept   개념 이름
     * @param visitorId 방문자 ID
     * @return 바뀐 추천 상태
     */
    @PostMapping(value = "/api/topic/{subject}/{concept}/like", consumes = MediaType.APPLICATION_JSON_VALUE)
    public LikeResult topic(@PathVariable String subject, @PathVariable String concept,
                            @RequestAttribute(VisitorCookieInterceptor.REQUEST_ATTR) String visitorId) {
        return statService.toggleTopicLike(subject, concept, visitorId);
    }

    /**
     * 문제의 추천을 켜거나 끈다.
     *
     * @param id        문제 id
     * @param visitorId 방문자 ID
     * @return 바뀐 추천 상태
     */
    @PostMapping(value = "/api/question/{id}/like", consumes = MediaType.APPLICATION_JSON_VALUE)
    public LikeResult question(@PathVariable String id,
                               @RequestAttribute(VisitorCookieInterceptor.REQUEST_ATTR) String visitorId) {
        return statService.toggleQuestionLike(id, visitorId);
    }
}