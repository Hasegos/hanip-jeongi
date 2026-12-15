package io.hasegos.hanipjeongi.service;

import io.hasegos.hanipjeongi.common.exception.NotFoundException;
import io.hasegos.hanipjeongi.dto.ContentMock;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 모의고사를 화면에 낼 값으로 고른다.
 */
@Service
@RequiredArgsConstructor
public class MockService {

    private final ContentLoader contentLoader;

    /**
     * 있는 모의고사를 회차 순서로 돌려준다.
     *
     * @return 모의고사 목록
     */
    public List<ContentMock> mocks() {
        return contentLoader.mockNumbers().stream().map(this::mock).toList();
    }

    /**
     * 모의고사 한 회를 돌려준다.
     *
     * @param n 회차
     * @return 모의고사
     * @throws NotFoundException 그 회차가 없을 때
     */
    public ContentMock mock(int n) {
        return contentLoader.mock(n).orElseThrow(() -> new NotFoundException("모의고사가 없습니다: " + n));
    }
}