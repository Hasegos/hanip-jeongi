package io.hasegos.hanipjeongi.common.config;

import org.apache.catalina.Container;
import org.apache.catalina.core.StandardHost;
import org.apache.catalina.valves.ErrorReportValve;
import org.springframework.boot.tomcat.servlet.TomcatServletWebServerFactory;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 주소 형식이 틀려 요청이 스프링에 닿기 전에 막힐 때 Tomcat 이 보여 주는 오류 화면에서 서버 정보와 예외 내용을 뺀다.
 */
@Configuration
public class TomcatErrorPageConfig {

    /**
     * 모든 호스트의 오류 화면 밸브를 {@link QuietErrorReportValve} 로 바꾼다.
     *
     * @return Tomcat 설정 콜백
     */
    @Bean
    public WebServerFactoryCustomizer<TomcatServletWebServerFactory> quietErrorPage() {
        return factory -> factory.addServerCustomizers(server -> {
            for (var service : server.findServices()) {
                for (Container host : service.getContainer().findChildren()) {
                    if (host instanceof StandardHost standardHost) {
                        standardHost.setErrorReportValveClass(QuietErrorReportValve.class.getName());
                    }
                }
            }
        });
    }

    /**
     * 서버 정보와 예외 내용을 보여 주지 않는 오류 화면 밸브. Tomcat 이 이름으로 만들므로 public 이어야 한다.
     */
    public static class QuietErrorReportValve extends ErrorReportValve {

        /**
         * 서버 정보와 보고서 출력을 끈다.
         */
        public QuietErrorReportValve() {
            setShowReport(false);
            setShowServerInfo(false);
        }
    }
}