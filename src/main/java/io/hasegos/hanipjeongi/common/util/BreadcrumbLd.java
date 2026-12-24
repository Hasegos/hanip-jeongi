package io.hasegos.hanipjeongi.common.util;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 화면의 이동 경로(홈 / 과목 / 개념)를 schema.org BreadcrumbList JSON-LD 로 바꾸는 유틸.
 * 직렬화는 템플릿의 {@code th:inline="javascript"} 가 한다.
 */
public final class BreadcrumbLd {

    /**
     * 인스턴스 생성을 막는다.
     */
    private BreadcrumbLd() {
    }

    /**
     * 이동 경로 한 칸.
     *
     * @param name 화면에 보이는 이름
     * @param path 사이트 안 경로 (슬래시로 시작)
     */
    public record Crumb(String name, String path) {
    }

    /**
     * 홈을 맨 앞에 붙여 BreadcrumbList 를 만든다. 마지막 칸은 현재 페이지다.
     *
     * @param baseUrl 끝 슬래시가 없는 사이트 주소
     * @param crumbs  홈 다음부터의 이동 경로, 현재 페이지가 마지막
     * @return JSON-LD 로 직렬화할 맵
     */
    public static Map<String, Object> build(String baseUrl, List<Crumb> crumbs) {
        List<Crumb> all = new ArrayList<>();
        all.add(new Crumb("홈", "/"));
        all.addAll(crumbs);

        List<Map<String, Object>> items = new ArrayList<>();
        for (int i = 0; i < all.size(); i++) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("@type", "ListItem");
            item.put("position", i + 1);
            item.put("name", all.get(i).name());
            item.put("item", baseUrl + all.get(i).path());
            items.add(item);
        }

        Map<String, Object> ld = new LinkedHashMap<>();
        ld.put("@context", "https://schema.org");
        ld.put("@type", "BreadcrumbList");
        ld.put("itemListElement", items);
        return ld;
    }
}