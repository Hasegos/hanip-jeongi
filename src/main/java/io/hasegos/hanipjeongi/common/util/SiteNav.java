package io.hasegos.hanipjeongi.common.util;

import io.hasegos.hanipjeongi.dto.FooterColumn;
import io.hasegos.hanipjeongi.dto.NavLink;
import io.hasegos.hanipjeongi.dto.SoonPage;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 머리말 · 바닥글 · "준비 중" 화면이 같이 쓰는 값.
 */
public final class SiteNav {

    public static final String SITE_NAME = "한입전기";

    public static final List<NavLink> SUBJECTS = List.of(
            new NavLink("전기자기학", "/electromagnetics/"),
            new NavLink("전력공학", "/power/"),
            new NavLink("전기기기", "/machines/"),
            new NavLink("회로이론", "/circuits/"),
            new NavLink("전기설비기술기준", "/regulations/"));

    public static final List<NavLink> MENU = List.of(
            new NavLink("홈", "/"),
            new NavLink("8주 계획", "/plan/"),
            new NavLink("이론", "/machines/transformer/"),
            new NavLink("문제풀이", "/quiz/"),
            new NavLink("모의고사", "/mock/1/"));

    public static final List<FooterColumn> FOOTER_COLUMNS = List.of(
            new FooterColumn("학습", MENU.subList(1, MENU.size())),
            new FooterColumn("과목", SUBJECTS),
            new FooterColumn("안내", List.of(
                    new NavLink("사이트 소개", "/about/"),
                    new NavLink("개인정보 안내", "/about/"),
                    new NavLink("오류 제보", "/about/"))));

    public static final Map<String, String> CERTS = certs();

    public static final Map<String, SoonPage> SOON_PAGES = soonPages();

    /**
     * 인스턴스를 만들지 않는다.
     */
    private SiteNav() {
    }

    /**
     * 자격증 키와 이름을 화면에 낼 순서로 만든다.
     *
     * @return 자격증 목록
     */
    private static Map<String, String> certs() {
        Map<String, String> certs = new LinkedHashMap<>();
        certs.put("craftsman", "기능사");
        certs.put("industrial", "산업기사");
        certs.put("engineer", "기사");
        return certs;
    }

    /**
     * "준비 중" 화면의 주소별 정보를 만든다.
     *
     * @return 주소와 화면 정보
     */
    private static Map<String, SoonPage> soonPages() {
        Map<String, SoonPage> pages = new LinkedHashMap<>();
        pages.put("/plan/", new SoonPage("8주 계획", "8주 계획"));
        pages.put("/quiz/", new SoonPage("문제풀이", "문제풀이"));
        pages.put("/mock/1/", new SoonPage("모의고사", "모의고사"));
        pages.put("/about/", new SoonPage("사이트 소개", ""));
        SUBJECTS.forEach(subject -> pages.put(subject.href(), new SoonPage(subject.label(), "이론")));
        return pages;
    }
}