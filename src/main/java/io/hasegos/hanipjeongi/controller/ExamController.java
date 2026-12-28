package io.hasegos.hanipjeongi.controller;

import io.hasegos.hanipjeongi.dto.ExamView;
import io.hasegos.hanipjeongi.service.ExamService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * 자격증 소개 화면 컨트롤러.
 */
@Slf4j
@Controller
@RequiredArgsConstructor
public class ExamController {

    private final ExamService examService;

    /**
     * 자격증 하나의 시험 구성, 과목별 이론, 3주 계획을 보여 준다.
     *
     * @param cert  자격증 키
     * @param model 화면 모델
     * @return 뷰 이름
     */
    @GetMapping("/exam/{cert:craftsman|industrial|engineer}/")
    public String exam(@PathVariable String cert, Model model) {
        log.info("자격증 소개 요청 - cert: {}", cert);
        ExamView exam = examService.getExam(cert);
        model.addAttribute("exam", exam);
        model.addAttribute("meta", examService.pageMeta(exam));
        return "exam";
    }
}