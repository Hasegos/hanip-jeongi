package io.hasegos.hanipjeongi.common.config;

import io.hasegos.hanipjeongi.common.util.SiteNav;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Spring MVC 공통 설정. 끝 슬래시가 없는 화면 주소를 정식 주소로 보낸다.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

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