package io.hasegos.hanipjeongi.common.util;

import io.hasegos.hanipjeongi.dto.FooterColumn;
import io.hasegos.hanipjeongi.dto.NavLink;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 머리말 · 바닥글 · "준비 중" 화면이 같이 쓰는 값.
 */
public final class SiteNav {

    public static final String SITE_NAME = "한입전기";
    public static final String CONTACT_EMAIL = "csw020106@naver.com";

    public static final List<NavLink> SUBJECTS = List.of(
            new NavLink("전기자기학", "/electromagnetics/"),
            new NavLink("전력공학", "/power/"),
            new NavLink("전기기기", "/machines/"),
            new NavLink("회로이론", "/circuits/"),
            new NavLink("전기설비기술기준", "/regulations/"),
            new NavLink("제어공학", "/control/"),
            new NavLink("전기설비", "/installation/"));

    public static final List<NavLink> MENU = List.of(
            new NavLink("홈", "/"),
            new NavLink("3주 계획", "/plan/"),
            new NavLink("이론", "/theory/"),
            new NavLink("문제풀이", "/quiz/"),
            new NavLink("모의고사", "/mock/"));

    public static final List<NavLink> EXAMS = List.of(
            new NavLink("전기기능사 필기", "/exam/craftsman/"),
            new NavLink("전기산업기사 필기", "/exam/industrial/"),
            new NavLink("전기기사 필기", "/exam/engineer/"));

    public static final List<FooterColumn> FOOTER_COLUMNS = List.of(
            new FooterColumn("자격증", EXAMS),
            new FooterColumn("학습", MENU.subList(1, MENU.size())),
            new FooterColumn("과목", SUBJECTS),
            new FooterColumn("안내", List.of(
                    new NavLink("소개", "/about/"),
                    new NavLink("이용 가이드", "/guide/"),
                    new NavLink("문의", "/about/#contact"),
                    new NavLink("개인정보처리방침", "/privacy/"),
                    new NavLink("이용약관", "/terms/"),
                    new NavLink("GitHub", "https://github.com/Hasegos"))));

    public static final Map<String, String> CERTS = certs();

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
}