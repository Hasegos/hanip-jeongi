package io.hasegos.hanipjeongi.common.util;

import java.util.List;
import java.util.Locale;

/**
 * User-Agent 로 봇을 가려낸다. 조회수에서 크롤러와 도구 호출을 빼는 데 쓴다.
 */
public final class BotDetector {

    private static final List<String> BOT_MARKERS = List.of(
            "bot", "crawl", "spider", "slurp", "curl/", "wget", "python-", "java/",
            "headless", "lighthouse", "monitor", "uptime", "preview", "facebookexternalhit"
    );

    /**
     * 인스턴스 생성을 막는다.
     */
    private BotDetector() {
    }

    /**
     * 봇이나 도구 호출로 보이는지 판단한다. UA 가 없으면 봇으로 본다.
     *
     * @param userAgent User-Agent 헤더 값
     * @return 봇이면 true
     */
    public static boolean isBot(String userAgent) {
        if (userAgent == null || userAgent.isBlank()) {
            return true;
        }
        String ua = userAgent.toLowerCase(Locale.ROOT);
        return BOT_MARKERS.stream().anyMatch(ua::contains);
    }
}