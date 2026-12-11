package io.hasegos.hanipjeongi.common.config;

import io.hasegos.hanipjeongi.common.interceptor.SecurityHeaderInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Spring MVC 공통 설정. 인터셉터를 등록한다.
 */
@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {

    private final SecurityHeaderInterceptor securityHeaderInterceptor;

    /**
     * 보안 헤더 인터셉터를 모든 경로에 등록한다.
     *
     * @param registry 인터셉터 등록 레지스트리
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(securityHeaderInterceptor).addPathPatterns("/**");
    }
}