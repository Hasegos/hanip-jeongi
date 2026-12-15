package io.hasegos.hanipjeongi.common.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * 모든 응답에 보안 헤더를 붙인다. AdSense 게시자 ID 가 있으면 nonce 방식 CSP 를 쓰고 화면에 {@code cspNonce} ·
 * {@code adsenseClient} 요청 속성을 넣는다.
 */
@Component
public class SecurityHeaderFilter extends OncePerRequestFilter {

    private static final String CSP = "default-src 'self'; style-src 'self' https://fonts.googleapis.com; "
            + "font-src https://fonts.gstatic.com; img-src 'self' data:; object-src 'none'; base-uri 'self'; "
            + "form-action 'self'; frame-ancestors 'none'";

    private static final String AD_CSP = "object-src 'none'; base-uri 'none'; form-action 'self'; "
            + "frame-ancestors 'none'; script-src 'nonce-%s' 'unsafe-inline' 'unsafe-eval' 'strict-dynamic' https: http:";

    private final SecureRandom random = new SecureRandom();
    private final String adsenseClient;

    /**
     * 게시자 ID 를 받아 형식을 확인한다.
     *
     * @param adsenseClient {@code ca-pub-} 로 시작하는 게시자 ID. 비어 있으면 광고를 켜지 않는다
     * @throws IllegalArgumentException 형식이 틀릴 때
     */
    public SecurityHeaderFilter(@Value("${hanip.adsense.client:}") String adsenseClient) {
        if (!adsenseClient.isBlank() && !adsenseClient.matches("ca-pub-\\d{16}")) {
            throw new IllegalArgumentException("ADSENSE_CLIENT 는 ca-pub- 뒤에 숫자 16자리여야 합니다");
        }
        this.adsenseClient = adsenseClient;
    }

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
        if (adsenseClient.isBlank()) {
            response.setHeader("Content-Security-Policy", CSP);
        } else {
            byte[] bytes = new byte[16];
            random.nextBytes(bytes);
            String nonce = Base64.getEncoder().encodeToString(bytes);
            request.setAttribute("cspNonce", nonce);
            request.setAttribute("adsenseClient", adsenseClient);
            response.setHeader("Content-Security-Policy", AD_CSP.formatted(nonce));
        }
        if (request.isSecure()) {
            response.setHeader("Strict-Transport-Security", "max-age=31536000");
        }
        response.setHeader("Permissions-Policy", "camera=(), microphone=(), geolocation=()");
        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setHeader("Referrer-Policy", "strict-origin-when-cross-origin");
        chain.doFilter(request, response);
    }
}