package io.hasegos.hanipjeongi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 한입전기 애플리케이션.
 */
@EnableScheduling
@SpringBootApplication
public class HanipjeongiApplication {

    /**
     * 애플리케이션을 시작한다.
     *
     * @param args 실행 인자
     */
    public static void main(String[] args) {
        SpringApplication.run(HanipjeongiApplication.class, args);
    }
}