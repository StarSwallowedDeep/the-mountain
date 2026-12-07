package com.themountain.api.config;

import com.themountain.api.exception.BusinessRuleException;
import com.themountain.api.exception.DormantAccountException;
import com.themountain.api.exception.ReferenceInUseException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 모든 API 오류를 {@code {"message": "..."}} 단일 형식으로 응답한다.
 * <p>
 * 상태 코드 규칙:
 * IllegalArgument/IllegalState → 400, NoSuchElement → 404, SecurityException → 403,
 * Authorization 헤더 누락 → 401,
 * BusinessRule/ResponseStatus/Spring 표준 예외 → 각 예외가 지정한 상태,
 * DB 제약 위반 → 409, 그 외 → 500.
 * </p>
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidation(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getDefaultMessage())
                .filter(Objects::nonNull)
                .collect(Collectors.joining(", "));
        return messageResponse(HttpStatus.BAD_REQUEST, message);
    }

    @ExceptionHandler(BusinessRuleException.class)
    public ResponseEntity<Map<String, String>> handleBusinessRule(BusinessRuleException ex) {
        if (ex.getStatus().is5xxServerError()) {
            log.error("업무 처리 중 서버 오류", ex);
        }
        return messageResponse(ex.getStatus(), ex.getMessage());
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, String>> handleResponseStatus(ResponseStatusException ex) {
        return messageResponse(ex.getStatusCode(), ex.getReason());
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<Map<String, String>> handleNotFound(NoSuchElementException ex) {
        return messageResponse(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
    public ResponseEntity<Map<String, String>> handleBadRequest(RuntimeException ex) {
        return messageResponse(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(SecurityException.class)
    public ResponseEntity<Map<String, String>> handleForbidden(SecurityException ex) {
        return messageResponse(HttpStatus.FORBIDDEN, ex.getMessage());
    }

    /** @RequestParam/@PathVariable 검증(@Validated) 실패 */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Map<String, String>> handleConstraintViolation(ConstraintViolationException ex) {
        String message = ex.getConstraintViolations().stream()
                .map(ConstraintViolation::getMessage)
                .filter(Objects::nonNull)
                .collect(Collectors.joining(", "));
        return messageResponse(HttpStatus.BAD_REQUEST, message);
    }

    /** Authorization 헤더가 없으면 로그인 필요(401), 그 외 헤더 누락은 400 */
    @ExceptionHandler(MissingRequestHeaderException.class)
    public ResponseEntity<Map<String, String>> handleMissingHeader(MissingRequestHeaderException ex) {
        if (HttpHeaders.AUTHORIZATION.equalsIgnoreCase(ex.getHeaderName())) {
            return messageResponse(HttpStatus.UNAUTHORIZED, "인증이 필요합니다.");
        }
        return messageResponse(HttpStatus.BAD_REQUEST, "필수 요청 헤더가 없습니다: " + ex.getHeaderName());
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<Map<String, String>> handleMissingParameter(MissingServletRequestParameterException ex) {
        return messageResponse(HttpStatus.BAD_REQUEST, "필수 요청 값이 없습니다: " + ex.getParameterName());
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, String>> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        return messageResponse(HttpStatus.BAD_REQUEST, "요청 값의 형식이 올바르지 않습니다: " + ex.getName());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> handleUnreadable(HttpMessageNotReadableException ex) {
        return messageResponse(HttpStatus.BAD_REQUEST, "요청 본문을 읽을 수 없습니다.");
    }

    /** 다른 데이터가 쓰는 항목의 삭제 요청. 화면이 사용 내역을 보여 주고 확인을 받아 force=true 로 다시 요청한다. */
    @ExceptionHandler(ReferenceInUseException.class)
    public ResponseEntity<Map<String, Object>> handleReferenceInUse(ReferenceInUseException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of(
                "message", ex.getMessage(),
                "requiresConfirm", !ex.isBlocked(),
                "blocked", ex.isBlocked(),
                "usages", ex.getUsages()
        ));
    }

    /** 휴면 고객의 로그인: 화면이 확인창을 띄우고 reactivate=true 로 다시 요청한다. */
    @ExceptionHandler(DormantAccountException.class)
    public ResponseEntity<Map<String, Object>> handleDormantAccount(DormantAccountException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of(
                "message", ex.getMessage(),
                "requiresReactivation", true
        ));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, String>> handleDataIntegrity(DataIntegrityViolationException ex) {
        // DB 오류 문구에는 중복된 값(이메일 등)이 포함될 수 있어 예외 종류만 남긴다.
        log.warn("데이터 제약 조건 위반: {}", ex.getMostSpecificCause().getClass().getSimpleName());
        return messageResponse(HttpStatus.CONFLICT, "데이터 제약 조건에 위배되어 처리할 수 없습니다.");
    }

    /** 목록 정렬(sort)에 엔티티에 없는 열을 보낸 경우 */
    @ExceptionHandler(org.springframework.data.mapping.PropertyReferenceException.class)
    public ResponseEntity<Map<String, String>> handleSortProperty(org.springframework.data.mapping.PropertyReferenceException ex) {
        return messageResponse(HttpStatus.BAD_REQUEST, "정렬할 수 없는 항목입니다.");
    }

    /** Spring MVC 표준 예외(405, 415, 누락 파라미터 등)는 원래 상태 코드를 유지하고, 나머지는 500으로 처리한다. */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleUnexpected(Exception ex) {
        if (ex instanceof ErrorResponse errorResponse) {
            return messageResponse(errorResponse.getStatusCode(), errorResponse.getBody().getDetail());
        }
        log.error("처리되지 않은 예외", ex);
        return messageResponse(HttpStatus.INTERNAL_SERVER_ERROR, "서버 오류가 발생했습니다.");
    }

    /** 기존 단일 message JSON 계약을 유지하며, message가 비어 있으면 상태 기본 문구를 사용한다. */
    private ResponseEntity<Map<String, String>> messageResponse(HttpStatusCode status, String message) {
        String body = (message == null || message.isBlank()) ? defaultMessage(status) : message;
        return ResponseEntity.status(status).body(Map.of("message", body));
    }

    private String defaultMessage(HttpStatusCode status) {
        HttpStatus resolved = HttpStatus.resolve(status.value());
        return resolved != null ? resolved.getReasonPhrase() : "Error";
    }
}
