package io.hasegos.hanipjeongi.controller;

import io.hasegos.hanipjeongi.common.util.SubjectSlugs;
import io.hasegos.hanipjeongi.dto.PageMeta;
import io.hasegos.hanipjeongi.service.SubjectService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * 이론 첫 화면(과목 고르기)과 과목별 이론 목록 컨트롤러.
 */
@Slf4j
@Controller
@RequiredArgsConstructor
public class SubjectController {

    private final SubjectService subjectService;

    /**
     * 과목을 고르는 화면을 보여 준다.
     *
     * @param model 화면 모델
     * @return 뷰 이름
     */
    @GetMapping("/theory/")
    public String theory(Model model) {
        log.info("이론 첫 화면 요청");
        model.addAttribute("subjectViews", subjectService.getSubjects());
        model.addAttribute("topicCerts", subjectService.certs());
        model.addAttribute("meta", PageMeta.of("/theory/", "전기기사 · 산업기사 · 기능사 필기 과목별 이론",
                "전기 필기 일곱 과목의 개념을 그림과 문제로 볼 수 있어요.", false));
        return "subject/index";
    }

    /**
     * 과목의 이론 목록을 보여 준다.
     *
     * @param subject 과목 주소
     * @param model   화면 모델
     * @return 뷰 이름
     */
    @GetMapping("/{subject:" + SubjectSlugs.PATTERN + "}/")
    public String subject(@PathVariable String subject, Model model) {
        log.info("과목 화면 요청 - subject: {}", subject);
        String path = subjectService.getPath(subject);
        model.addAttribute("path", path);
        model.addAttribute("topicCerts", subjectService.certs());
        model.addAttribute("subjectView", subjectService.getSubject(path));
        model.addAttribute("meta", subjectService.pageMeta(path));
        return "subject/subject";
    }
}