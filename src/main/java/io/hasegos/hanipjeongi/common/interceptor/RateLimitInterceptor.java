package io.hasegos.hanipjeongi.common.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 같은 IP 의 쓰기 요청(POST)을 시간창마다 일정 횟수로 막는다. 쿠키 없이 요청해 방문자 ID 를 새로 받는 식으로
 * 추천과 풀이 통계를 부풀리는 일을 줄인다. 상태는 메모리에만 두므로 서버를 여러 대 쓰면 대수만큼 허용된다.
 */
@Slf4j
@Component
public class RateLimitInterceptor implements HandlerInterceptor {

    private static final int MAX_POSTS = 120;
    private static final long WINDOW_MILLIS = 60_000;
    private static final int CLEAN_SIZE = 10_000;

    private final Map<String, Window> windows = new ConcurrentHashMap<>();

    /**
     * POST 요청이 시간창 안의 허용 횟수를 넘으면 429 로 응답하고 막는다.
     *
     * @param request  현재 HTTP 요청
     * @param response 현재 HTTP 응답
     * @param handler  실행될 핸들러
     * @return 허용되면 true, 넘으면 false
     * @throws Exception 오류 응답을 보내지 못했을 때
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        if (!"POST".equals(request.getMethod())) {
            return true;
        }
        long now = System.currentTimeMillis();
        if (windows.size() > CLEAN_SIZE) {
            windows.values().removeIf(window -> now - window.start() >= WINDOW_MILLIS);
        }
        Window window = windows.merge(request.getRemoteAddr(), new Window(now, 1), (old, added) ->
                now - old.start() >= WINDOW_MILLIS ? added : new Window(old.start(), old.count() + 1));
        if (window.count() > MAX_POSTS) {
            log.warn("요청이 너무 많음 - IP: {}", request.getRemoteAddr());
            response.setHeader("Retry-After", String.valueOf(WINDOW_MILLIS / 1000));
            response.sendError(HttpStatus.TOO_MANY_REQUESTS.value());
            return false;
        }
        return true;
    }

    /**
     * 시간창 하나의 시작 시각과 그 안의 요청 수.
     *
     * @param start 시간창을 연 시각 (밀리초)
     * @param count 시간창 안의 요청 수
     */
    private record Window(long start, int count) {
    }
}