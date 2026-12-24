package io.hasegos.hanipjeongi.common.util;

import org.springframework.core.io.ClassPathResource;

/**
 * 링크 미리보기(OG) 이미지의 주소를 구하는 유틸. 이미지는 {@code scripts/gen_og_images.py} 가 만든다.
 */
public final class OgImages {

    private static final String FOLDER = "/img/og";

    /**
     * 인스턴스 생성을 막는다.
     */
    private OgImages() {
    }

    /**
     * 페이지의 미리보기 이미지 주소를 돌려준다. 페이지 전용 이미지가 없으면 대표 이미지를 쓴다.
     *
     * @param path 사이트 안 경로 (슬래시로 시작하고 끝난다)
     * @return 절대 URL
     */
    public static String url(String path) {
        String image = FOLDER + path.substring(0, path.length() - 1) + ".png";
        boolean exists = path.length() > 1 && new ClassPathResource("static" + image).exists();
        return SiteUrls.BASE + (exists ? image : FOLDER + "/home.png");
    }
}