package io.hasegos.hanipjeongi.common.exception;

/**
 * 요청한 콘텐츠가 없을 때 404 로 응답하게 하는 예외.
 */
public class NotFoundException extends RuntimeException {

    /**
     * 설명을 담아 만든다.
     *
     * @param message 무엇이 없는지
     */
    public NotFoundException(String message) {
        super(message);
    }
}