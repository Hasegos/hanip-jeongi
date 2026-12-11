package io.hasegos.hanipjeongi.common.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * 화면 · 정적 파일 · Actuator 를 포함한 모든 응답에 보안 헤더를 붙인다. 외부 자원은 Google 글꼴만 허용한다.
 */
@Component
public class SecurityHeaderFilter extends OncePerRequestFilter {

    private static final String CSP = "default-src 'self'; style-src 'self' https://fonts.googleapis.com; "
            + "font-src https://fonts.gstatic.com; img-src 'self' data:; object-src 'none'; base-uri 'self'; "
            + "form-action 'self'; frame-ancestors 'none'";

    /**
     * 응답이 쓰이기 전에 헤더를 넣고 다음 필터로 넘긴다.
     *
     * @param request  현재 HTTP 요청
     * @param response 현재 HTTP 응답
     * @param chain    남은 필터
     * @throws ServletException 다음 필터가 실패할 때
     * @throws IOException      응답을 쓰지 못할 때
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        response.setHeader("Content-Security-Policy", CSP);
        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setHeader("Referrer-Policy", "strict-origin-when-cross-origin");
        chain.doFilter(request, response);
    }
}