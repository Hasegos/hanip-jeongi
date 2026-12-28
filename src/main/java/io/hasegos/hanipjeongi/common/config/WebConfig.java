package io.hasegos.hanipjeongi.common.config;

import io.hasegos.hanipjeongi.common.interceptor.AccessLogInterceptor;
import io.hasegos.hanipjeongi.common.interceptor.HostValidationInterceptor;
import io.hasegos.hanipjeongi.common.interceptor.RateLimitInterceptor;
import io.hasegos.hanipjeongi.common.interceptor.VisitorCookieInterceptor;
import io.hasegos.hanipjeongi.common.util.SiteNav;
import io.hasegos.hanipjeongi.common.util.SubjectSlugs;
import io.hasegos.hanipjeongi.dto.ContentTopic;
import io.hasegos.hanipjeongi.service.ContentLoader;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.mvc.WebContentInterceptor;

import java.time.Duration;
import java.util.Arrays;
import java.util.stream.Stream;

/**
 * Spring MVC 공통 설정. Host 검증, 접속 기록, 요청 제한, 방문자 쿠키를 걸고, 끝 슬래시가 없는 화면 주소를 정식 주소로 보낸다.
 */
@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {

    private static final String[] STATIC_PATHS = {"/actuator/**", "/css/**", "/js/**", "/img/**", "/fonts/**", "/favicon.ico"};
    private static final String[] HASHED_PATHS = {"/css/**", "/js/**", "/fonts/**"};

    private final AccessLogInterceptor accessLogInterceptor;
    private final HostValidationInterceptor hostValidationInterceptor;
    private final RateLimitInterceptor rateLimitInterceptor;
    private final VisitorCookieInterceptor visitorCookieInterceptor;
    private final ContentLoader contentLoader;

    /**
     * Host 검증, 접속 기록, API 요청 제한, 방문자 쿠키 순서로 걸고, 주소에 내용 해시가 붙는 파일은 1년 동안 캐시하게 한다.
     *
     * @param registry 인터셉터 등록 레지스트리
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(hostValidationInterceptor)
                .addPathPatterns("/**")
                .order(1);
        registry.addInterceptor(accessLogInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(STATIC_PATHS)
                .order(2);
        registry.addInterceptor(rateLimitInterceptor)
                .addPathPatterns("/api/**")
                .order(3);
        registry.addInterceptor(visitorCookieInterceptor)
                .addPathPatterns(visitorPaths())
                .order(4);
        WebContentInterceptor cache = new WebContentInterceptor();
        cache.addCacheMapping(CacheControl.maxAge(Duration.ofDays(365)).cachePublic().immutable(), HASHED_PATHS);
        registry.addInterceptor(cache)
                .addPathPatterns(HASHED_PATHS)
                .order(5);
    }

    /**
     * 방문자 쿠키가 필요한 경로를 만든다.
     *
     * @return 경로 패턴 배열
     */
    private static String[] visitorPaths() {
        return Stream.concat(
                Arrays.stream(SubjectSlugs.PATTERN.split("\\|")).map(subject -> "/" + subject + "/*/"),
                Stream.of("/api/**")
        ).toArray(String[]::new);
    }

    /**
     * 화면 주소마다 슬래시 없는 주소의 리다이렉트를 등록한다.
     *
     * @param registry 뷰 컨트롤러 등록 레지스트리
     */
    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        contentLoader.mockNumbers().forEach(n -> redirect(registry, "/mock/" + n + "/"));
        contentLoader.topics().stream().map(ContentTopic::path).forEach(path -> redirect(registry, path));
        redirect(registry, "/plan/");
        redirect(registry, "/theory/");
        SiteNav.SUBJECTS.forEach(subject -> redirect(registry, subject.href()));
        SiteNav.EXAMS.forEach(exam -> redirect(registry, exam.href()));
        redirect(registry, "/quiz/");
        redirect(registry, "/mock/");
        redirect(registry, "/about/");
        redirect(registry, "/guide/");
        redirect(registry, "/privacy/");
        redirect(registry, "/terms/");
    }

    /**
     * 끝 슬래시를 뗀 주소를 원래 주소로 영구 이동(301)시킨다.
     *
     * @param registry 뷰 컨트롤러 등록 레지스트리
     * @param path     끝이 슬래시인 정식 주소
     */
    private static void redirect(ViewControllerRegistry registry, String path) {
        registry.addRedirectViewController(path.substring(0, path.length() - 1), path)
                .setStatusCode(HttpStatus.MOVED_PERMANENTLY);
    }
}