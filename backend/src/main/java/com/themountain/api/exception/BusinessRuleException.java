package com.themountain.api.exception;

import org.springframework.http.HttpStatus;

/** 업무 규칙 위반 또는 리소스 상태 오류를 API 계층에 전달하는 예외. */
public class BusinessRuleException extends RuntimeException {
    private final HttpStatus status;

    public BusinessRuleException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public BusinessRuleException(HttpStatus status, String message, Throwable cause) {
        super(message, cause);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public static BusinessRuleException badRequest(String message) {
        return new BusinessRuleException(HttpStatus.BAD_REQUEST, message);
    }

    /** 로그인이 필요하거나 토큰이 유효하지 않을 때 (프론트는 로그인 화면으로 이동) */
    public static BusinessRuleException unauthorized(String message) {
        return new BusinessRuleException(HttpStatus.UNAUTHORIZED, message);
    }

    /** 로그인은 되었지만 해당 기능 권한이 없을 때 */
    public static BusinessRuleException forbidden(String message) {
        return new BusinessRuleException(HttpStatus.FORBIDDEN, message);
    }

    public static BusinessRuleException notFound(String message) {
        return new BusinessRuleException(HttpStatus.NOT_FOUND, message);
    }

    public static BusinessRuleException conflict(String message) {
        return new BusinessRuleException(HttpStatus.CONFLICT, message);
    }
}
