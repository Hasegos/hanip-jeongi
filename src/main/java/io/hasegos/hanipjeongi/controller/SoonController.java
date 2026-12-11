package io.hasegos.hanipjeongi.controller;

import io.hasegos.hanipjeongi.common.util.SiteNav;
import io.hasegos.hanipjeongi.dto.SoonPage;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 아직 없는 화면을 "준비 중" 으로 보여 주는 컨트롤러.
 */
@Controller
public class SoonController {

    /**
     * "준비 중" 화면을 보여 준다. 주소를 늘리면 {@link SiteNav#SOON_PAGES} 에도 더한다.
     *
     * @param request 현재 HTTP 요청
     * @param model   화면 모델
     * @return 뷰 이름
     */
    @GetMapping({"/plan/", "/quiz/", "/mock/1/", "/about/", "/electromagnetics/", "/power/", "/machines/",
            "/circuits/", "/regulations/"})
    public String soon(HttpServletRequest request, Model model) {
        SoonPage page = SiteNav.SOON_PAGES.get(request.getRequestURI());
        model.addAttribute("page", page);
        return "soon";
    }
}