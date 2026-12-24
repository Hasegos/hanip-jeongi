package io.hasegos.hanipjeongi.common.handler;

import io.hasegos.hanipjeongi.common.util.SiteNav;
import io.hasegos.hanipjeongi.common.util.SiteUrls;
import io.hasegos.hanipjeongi.dto.FooterColumn;
import io.hasegos.hanipjeongi.dto.NavLink;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.List;
import java.util.Map;

/**
 * 모든 화면의 모델에 사이트 주소와 머리말 · 바닥글 값을 넣는다.
 */
@ControllerAdvice(basePackages = "io.hasegos.hanipjeongi.controller")
@RequiredArgsConstructor
public class NavModelAdvice {

    private final SiteUrls siteUrls;

    /**
     * 사이트 주소를 넣는다.
     *
     * @return 끝 슬래시가 없는 주소
     */
    @ModelAttribute("siteUrl")
    public String siteUrl() {
        return siteUrls.base();
    }

    /**
     * 사이트 이름을 넣는다.
     *
     * @return 사이트 이름
     */
    @ModelAttribute("siteName")
    public String siteName() {
        return SiteNav.SITE_NAME;
    }

    /**
     * 연락 이메일을 넣는다.
     *
     * @return 오류 제보를 받는 주소
     */
    @ModelAttribute("contactEmail")
    public String contactEmail() {
        return SiteNav.CONTACT_EMAIL;
    }

    /**
     * 과목 목록을 넣는다.
     *
     * @return 과목 이름과 주소
     */
    @ModelAttribute("subjects")
    public List<NavLink> subjects() {
        return SiteNav.SUBJECTS;
    }

    /**
     * 머리말 메뉴를 넣는다.
     *
     * @return 메뉴 목록
     */
    @ModelAttribute("menu")
    public List<NavLink> menu() {
        return SiteNav.MENU;
    }

    /**
     * 바닥글 열을 넣는다.
     *
     * @return 열 목록
     */
    @ModelAttribute("footerColumns")
    public List<FooterColumn> footerColumns() {
        return SiteNav.FOOTER_COLUMNS;
    }

    /**
     * 자격증 선택 값을 넣는다.
     *
     * @return 자격증 키와 이름
     */
    @ModelAttribute("certs")
    public Map<String, String> certs() {
        return SiteNav.CERTS;
    }
}