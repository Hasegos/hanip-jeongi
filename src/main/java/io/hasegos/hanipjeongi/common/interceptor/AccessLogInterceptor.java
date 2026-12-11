package io.hasegos.hanipjeongi.common.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 접속 기록을 {@code ACCESS} 로거에 남긴다.
 */
@Slf4j(topic = "ACCESS")
@Component
public class AccessLogInterceptor implements HandlerInterceptor {

    private static final int MAX_UA_LENGTH = 200;

    /**
     * IP, 메서드, 주소, User-Agent 를 남긴다. User-Agent 는 줄바꿈 · 탭을 {@code _} 로 바꾸고 200자로 자른다.
     *
     * @param request  현재 HTTP 요청
     * @param response 현재 HTTP 응답
     * @param handler  실행될 핸들러
     * @return 항상 true
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String ua = request.getHeader("User-Agent");
        if (ua == null) {
            ua = "unknown";
        } else {
            ua = ua.replaceAll("[\r\n\t]", "_");
            ua = ua.substring(0, Math.min(ua.length(), MAX_UA_LENGTH));
        }

        log.info("IP={} METHOD={} URI={} UA={}",
                request.getRemoteAddr(), request.getMethod(), request.getRequestURI(), ua);
        return true;
    }
}