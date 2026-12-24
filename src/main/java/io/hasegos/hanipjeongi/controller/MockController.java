package io.hasegos.hanipjeongi.controller;

import io.hasegos.hanipjeongi.common.util.SiteNav;
import io.hasegos.hanipjeongi.dto.ContentMock;
import io.hasegos.hanipjeongi.dto.NavLink;
import io.hasegos.hanipjeongi.dto.PageMeta;
import io.hasegos.hanipjeongi.service.MockService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 모의고사 화면 컨트롤러. 문제는 화면이 API 로 받는다.
 */
@Slf4j
@Controller
@RequiredArgsConstructor
public class MockController {

    private final MockService mockService;

    /**
     * 모의고사 회차 목록을 보여 준다.
     *
     * @param model 화면 모델
     * @return 뷰 이름
     */
    @GetMapping("/mock/")
    public String list(Model model) {
        log.info("모의고사 목록 요청");
        model.addAttribute("mocks", mockService.mocks());
        model.addAttribute("meta", PageMeta.of("/mock/", "전기기사 · 산업기사 · 기능사 필기 모의고사",
                "전기기사 · 산업기사 · 기능사 필기 모의고사. 실제 시험과 같은 문항 수와 시간으로 풀어요.", false));
        return "mock-list";
    }

    /**
     * 모의고사 시작 화면을 보여 준다. 풀이와 결과는 같은 화면에서 이어진다.
     *
     * @param n     회차
     * @param model 화면 모델
     * @return 뷰 이름
     */
    @GetMapping("/mock/{n:[1-9][0-9]{0,2}}/")
    public String mock(@PathVariable int n, Model model) {
        log.info("모의고사 페이지 요청 - n: {}", n);
        ContentMock mock = mockService.mock(n);
        Map<String, String> subjectNames = new LinkedHashMap<>();
        for (NavLink subject : SiteNav.SUBJECTS) {
            subjectNames.put(subject.href().replace("/", ""), subject.label());
        }
        model.addAttribute("mock", mock);
        model.addAttribute("subjectNames", subjectNames);
        model.addAttribute("meta", PageMeta.of("/mock/" + n + "/", mock.title(), null, true));
        return "mock";
    }
}