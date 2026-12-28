package io.hasegos.hanipjeongi.controller;

import io.hasegos.hanipjeongi.service.SubjectService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 이론 검색 API.
 */
@RestController
@RequiredArgsConstructor
public class TheoryApiController {

    private final SubjectService subjectService;

    /**
     * 이론마다 검색할 본문 글을 돌려준다.
     *
     * @return 이론 주소와 본문 글
     */
    @GetMapping("/api/theory")
    public Map<String, String> texts() {
        return subjectService.searchTexts();
    }
}