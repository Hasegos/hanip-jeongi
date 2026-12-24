package io.hasegos.hanipjeongi.common.handler;

import io.hasegos.hanipjeongi.common.exception.BadRequestException;
import io.hasegos.hanipjeongi.common.exception.NotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.ui.Model;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * 전역 예외 처리. 화면 요청은 실제 상태 코드의 오류 화면을 내고, 서버 오류만 {@code error} 로 남긴다.
 * 요청 · 응답 형식이 맞지 않는 경우(415, 406)는 상태 코드만 돌려준다.
 */
@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final String VIEW = "error/error";

    /**
     * 매핑도 정적 파일도 없는 주소를 처리한다. (404) 정적 파일 경로에 걸린 1년 캐시가 404 에 남지 않게 한다.
     *
     * @param request  현재 HTTP 요청
     * @param response 현재 HTTP 응답
     * @param model    화면 모델
     * @return 브라우저 요청이면 오류 화면, 아니면 404 응답
     */
    @ExceptionHandler(NoResourceFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Object noResource(HttpServletRequest request, HttpServletResponse response, Model model) {
        response.setHeader(HttpHeaders.CACHE_CONTROL, CacheControl.noStore().getHeaderValue());
        if (!isBrowserRequest(request)) {
            return ResponseEntity.notFound().build();
        }
        log.warn("[404] URI: {}", request.getRequestURI());
        return view(model, "찾을 수 없는 페이지예요");
    }

    /**
     * 없는 콘텐츠 요청을 처리한다. (404)
     *
     * @param e     발생한 예외
     * @param model 화면 모델
     * @return 오류 화면
     */
    @ExceptionHandler(NotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String notFound(NotFoundException e, Model model) {
        log.warn("[404] {}", e.getMessage());
        return view(model, "찾을 수 없는 페이지예요");
    }

    /**
     * 틀린 요청 값을 처리한다. (400)
     *
     * @param e       발생한 예외
     * @param request 현재 HTTP 요청
     * @param model   화면 모델
     * @return 브라우저 요청이면 오류 화면, 아니면 400 응답
     */
    @ExceptionHandler({BadRequestException.class, HttpMessageNotReadableException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Object badRequest(Exception e, HttpServletRequest request, Model model) {
        log.warn("[400] URI: {}, {}", request.getRequestURI(), e.getClass().getSimpleName());
        if (!isBrowserRequest(request)) {
            return ResponseEntity.badRequest().build();
        }
        return view(model, "잘못된 요청이에요");
    }

    /**
     * 지원하지 않는 메서드를 처리한다. (405)
     *
     * @param request 현재 HTTP 요청
     * @param model   화면 모델
     * @return 브라우저 요청이면 오류 화면, 아니면 405 응답
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    @ResponseStatus(HttpStatus.METHOD_NOT_ALLOWED)
    public Object methodNotSupported(HttpServletRequest request, Model model) {
        log.warn("[405] {} {}", request.getMethod(), request.getRequestURI());
        if (!isBrowserRequest(request)) {
            return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).build();
        }
        return view(model, "잘못된 요청이에요");
    }

    /**
     * 지원하지 않는 Content-Type 을 처리한다. (415)
     *
     * @param request 현재 HTTP 요청
     * @return 415 응답
     */
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<Void> mediaTypeNotSupported(HttpServletRequest request) {
        log.warn("[415] {} {}", request.getMethod(), request.getRequestURI());
        return ResponseEntity.status(HttpStatus.UNSUPPORTED_MEDIA_TYPE).build();
    }

    /**
     * 맞출 수 없는 응답 형식을 처리한다. (406)
     *
     * @param request 현재 HTTP 요청
     * @return 406 응답
     */
    @ExceptionHandler(HttpMediaTypeNotAcceptableException.class)
    public ResponseEntity<Void> mediaTypeNotAcceptable(HttpServletRequest request) {
        log.warn("[406] {} {}", request.getMethod(), request.getRequestURI());
        return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE).build();
    }

    /**
     * 처리하지 않은 모든 예외를 처리한다. (500)
     *
     * @param e     발생한 예외
     * @param model 화면 모델
     * @return 오류 화면
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String unexpected(Exception e, Model model) {
        log.error("[500] {}", e.getMessage(), e);
        return view(model, "서버에서 오류가 났어요. 잠시 후 다시 시도해 주세요.");
    }

    /**
     * 오류 화면에 보일 글을 담는다.
     *
     * @param model   화면 모델
     * @param message 보일 글
     * @return 오류 화면 이름
     */
    private static String view(Model model, String message) {
        model.addAttribute("message", message);
        return VIEW;
    }

    /**
     * {@code Accept} 에 {@code text/html} 이 있으면 브라우저 요청으로 본다.
     *
     * @param request 현재 HTTP 요청
     * @return 브라우저 요청이면 true
     */
    private static boolean isBrowserRequest(HttpServletRequest request) {
        String accept = request.getHeader("Accept");
        return accept != null && accept.contains("text/html");
    }
}