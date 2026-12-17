package com.project.mes.common.exception;

import com.project.mes.common.response.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    // 비즈니스 예외 처리
    @ExceptionHandler(CustomException.class)
    public ResponseEntity<ApiResponse<Void>> handleCustomException(CustomException exception) {
        BaseErrorCode errorCode = exception.getErrorCode();

        return ResponseEntity.status(errorCode.getStatus()).body(ApiResponse.fail(errorCode));
    }

    // 예상하지 못한 예외 처리
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleException(Exception exception) {
        log.error("예상하지 못한 오류 발생", exception);

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ApiResponse.fail(CommonErrorCode.INTERNAL_SERVER_ERROR));
    }

    // 스프링 MVC 요청 처리 예외
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception exception, Object body, HttpHeaders headers, HttpStatusCode statusCode, WebRequest request
    ) {
        HttpStatus status = HttpStatus.resolve(statusCode.value());

        String code = status != null ? status.name() : "HTTP_" + statusCode.value();

        String message = switch (statusCode.value()) {
            case 400 -> "잘못된 요청입니다.";
            case 404 -> "요청한 리소스를 찾을 수 없습니다.";
            case 405 -> "지원하지 않는 HTTP 메서드입니다.";
            case 415 -> "지원하지 않는 데이터 형식입니다.";
            default -> statusCode.is5xxServerError() ? "서버 내부 오류가 발생했습니다." : "요청을 처리할 수 없습니다.";
        };

        if (statusCode.is5xxServerError()) {
            log.error("서버 내부 오류 발생", exception);
        }

        return super.handleExceptionInternal(exception, ApiResponse.fail(code, message), headers, statusCode, request);
    }
}
