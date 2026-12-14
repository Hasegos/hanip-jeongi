package io.hasegos.hanipjeongi.controller;

import io.hasegos.hanipjeongi.common.exception.NotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * 광고 판매자 확인 파일(ads.txt)을 처리하는 컨트롤러.
 */
@Controller
public class AdsController {

    private static final String GOOGLE_AUTHORITY = "f08c47fec0942fa0";

    private final String adsenseClient;

    /**
     * 게시자 ID 를 받는다. 형식은 {@code SecurityHeaderFilter} 가 시작할 때 확인한다.
     *
     * @param adsenseClient {@code ca-pub-} 로 시작하는 게시자 ID. 비어 있으면 파일이 없다
     */
    public AdsController(@Value("${hanip.adsense.client:}") String adsenseClient) {
        this.adsenseClient = adsenseClient;
    }

    /**
     * ads.txt 를 만들어 돌려준다.
     *
     * @return 판매자 한 줄
     * @throws NotFoundException 게시자 ID 가 없을 때
     */
    @GetMapping(value = "/ads.txt", produces = MediaType.TEXT_PLAIN_VALUE)
    @ResponseBody
    public String adsTxt() {
        if (adsenseClient.isBlank()) {
            throw new NotFoundException("광고를 켜지 않았습니다");
        }
        return "google.com, " + adsenseClient.substring("ca-".length()) + ", DIRECT, " + GOOGLE_AUTHORITY + "\n";
    }
}