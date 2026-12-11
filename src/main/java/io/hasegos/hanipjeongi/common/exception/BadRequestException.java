package io.hasegos.hanipjeongi.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * 요청 값이 틀렸을 때 400 으로 응답하게 하는 예외.
 */
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class BadRequestException extends RuntimeException {

    /**
     * 설명을 담아 만든다.
     *
     * @param message 무엇이 틀렸는지
     */
    public BadRequestException(String message) {
        super(message);
    }
}