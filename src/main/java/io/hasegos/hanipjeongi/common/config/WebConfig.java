package io.hasegos.hanipjeongi.common.config;

import io.hasegos.hanipjeongi.common.interceptor.VisitorCookieInterceptor;
import io.hasegos.hanipjeongi.common.util.SiteNav;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Spring MVC 공통 설정. 방문자 쿠키를 걸고, 끝 슬래시가 없는 화면 주소를 정식 주소로 보낸다.
 */
@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {

    private final VisitorCookieInterceptor visitorCookieInterceptor;

    /**
     * 방문자 쿠키는 쓰는 곳인 이론 페이지와 API 에만 발급한다.
     *
     * @param registry 인터셉터 등록 레지스트리
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(visitorCookieInterceptor)
                .addPathPatterns("/machines/transformer/", "/api/**");
    }

    /**
     * 화면 주소마다 슬래시 없는 주소의 리다이렉트를 등록한다.
     *
     * @param registry 뷰 컨트롤러 등록 레지스트리
     */
    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        SiteNav.SOON_PAGES.keySet().forEach(path -> redirect(registry, path));
        redirect(registry, "/machines/transformer/");
    }

    /**
     * 끝 슬래시를 뗀 주소를 원래 주소로 보낸다.
     *
     * @param registry 뷰 컨트롤러 등록 레지스트리
     * @param path     끝이 슬래시인 정식 주소
     */
    private static void redirect(ViewControllerRegistry registry, String path) {
        registry.addRedirectViewController(path.substring(0, path.length() - 1), path);
    }
}