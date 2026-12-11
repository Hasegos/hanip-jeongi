package io.hasegos.hanipjeongi.common.interceptor;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.UUID;
import java.util.regex.Pattern;

/**
 * 익명 방문자 쿠키 {@value #COOKIE_NAME} 를 발급하고 요청 속성 {@value #REQUEST_ATTR} 로 넘긴다.
 * 값이 UUID 모양이 아니면 버리고 새로 발급한다.
 */
@Component
public class VisitorCookieInterceptor implements HandlerInterceptor {

    public static final String COOKIE_NAME = "cv";
    public static final String REQUEST_ATTR = "visitorId";

    private static final int MAX_AGE_SECONDS = 60 * 60 * 24 * 365;
    private static final Pattern VISITOR_ID =
            Pattern.compile("^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$");

    /**
     * 방문자 쿠키를 읽고, 없거나 형식이 틀리면 새로 발급한다.
     *
     * @param request  현재 HTTP 요청
     * @param response 현재 HTTP 응답
     * @param handler  실행될 핸들러
     * @return 항상 true
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String visitorId = readVisitorCookie(request);

        if (visitorId == null) {
            visitorId = UUID.randomUUID().toString();
            response.addCookie(buildVisitorCookie(visitorId));
        }

        request.setAttribute(REQUEST_ATTR, visitorId);
        return true;
    }

    /**
     * 요청 쿠키에서 방문자 ID 를 읽는다.
     *
     * @param request 현재 HTTP 요청
     * @return 방문자 ID. 없거나 UUID 모양이 아니면 null
     */
    private String readVisitorCookie(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return null;
        }
        for (Cookie cookie : cookies) {
            if (COOKIE_NAME.equals(cookie.getName())) {
                String value = cookie.getValue();
                return value != null && VISITOR_ID.matcher(value).matches() ? value : null;
            }
        }
        return null;
    }

    /**
     * 1년짜리 방문자 쿠키를 만든다. HttpOnly, Secure, SameSite=Lax 를 건다.
     *
     * @param visitorId 방문자 ID
     * @return 방문자 쿠키
     */
    private Cookie buildVisitorCookie(String visitorId) {
        Cookie cookie = new Cookie(COOKIE_NAME, visitorId);
        cookie.setPath("/");
        cookie.setHttpOnly(true);
        cookie.setSecure(true);
        cookie.setMaxAge(MAX_AGE_SECONDS);
        cookie.setAttribute("SameSite", "Lax");
        return cookie;
    }
}