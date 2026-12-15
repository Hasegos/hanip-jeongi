package io.hasegos.hanipjeongi.controller;

import io.hasegos.hanipjeongi.dto.ContentMock;
import io.hasegos.hanipjeongi.service.MockService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

/**
 * 모의고사 문제 API.
 */
@RestController
@RequiredArgsConstructor
public class MockApiController {

    private final MockService mockService;

    /**
     * 모의고사 한 회의 문제를 돌려준다.
     *
     * @param n 회차
     * @return 모의고사
     */
    @GetMapping("/api/mock/{n:[1-9][0-9]{0,2}}")
    public ContentMock mock(@PathVariable int n) {
        return mockService.mock(n);
    }
}