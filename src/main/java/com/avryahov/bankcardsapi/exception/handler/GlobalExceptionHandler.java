package com.avryahov.bankcardsapi.exception.handler;

import com.avryahov.bankcardsapi.domain.dto.wrapper.ErrorResponse;
import com.avryahov.bankcardsapi.exception.base.BaseAppException;
import com.avryahov.bankcardsapi.exception.base.ExceptionDomainZone;
import com.avryahov.bankcardsapi.exception.base.ExceptionPriority;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(BaseAppException.class)
    public ResponseEntity<@NonNull ErrorResponse> handleBaseAppException(BaseAppException ex, HttpServletRequest request) {
        HttpStatus status = ex.getHttpStatus();
        logAppException(ex, request);
        ErrorResponse body = ErrorResponse.of(
                status.value(),
                ex.getMessage(),
                ex.getFormattedCode(),
                ex.getDetails(),
                request.getRequestURI()
        );
        return ResponseEntity.status(status).body(body);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<@NonNull ErrorResponse> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex,
            HttpServletRequest request
    ) {
        Map<String, String> errors = new LinkedHashMap<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            errors.put(fieldError.getField(), fieldError.getDefaultMessage());
        }

        ErrorResponse body = ErrorResponse.of(
                HttpStatus.BAD_REQUEST.value(),
                "Validation failed",
                ExceptionDomainZone.VALIDATION.format(4000),
                errors,
                request.getRequestURI()
        );
        log.warn("Validation error path={} method={} details={}", request.getRequestURI(), request.getMethod(), errors);
        return ResponseEntity.badRequest().body(body);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<@NonNull ErrorResponse> handleConstraintViolation(
            ConstraintViolationException ex,
            HttpServletRequest request
    ) {
        Map<String, String> errors = new LinkedHashMap<>();
        ex.getConstraintViolations().forEach(violation ->
                errors.put(violation.getPropertyPath().toString(), violation.getMessage())
        );

        ErrorResponse body = ErrorResponse.of(
                HttpStatus.BAD_REQUEST.value(),
                "Validation failed",
                ExceptionDomainZone.VALIDATION.format(4000),
                errors,
                request.getRequestURI()
        );
        log.warn("Constraint violation path={} method={} details={}", request.getRequestURI(), request.getMethod(), errors);
        return ResponseEntity.badRequest().body(body);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<@NonNull ErrorResponse> handleUnreadableMessage(
            HttpMessageNotReadableException ex,
            HttpServletRequest request
    ) {
        ErrorResponse body = ErrorResponse.of(
                HttpStatus.BAD_REQUEST.value(),
                "Malformed request body",
                ExceptionDomainZone.VALIDATION.format(4002),
                Map.of("payload", ex.getMostSpecificCause().getMessage()),
                request.getRequestURI()
        );
        log.warn("Unreadable payload path={} method={} reason={}", request.getRequestURI(), request.getMethod(), ex.getMostSpecificCause().getMessage());
        return ResponseEntity.badRequest().body(body);
    }

    @ExceptionHandler({AuthorizationDeniedException.class, AccessDeniedException.class})
    public ResponseEntity<@NonNull ErrorResponse> handleAccessDenied(
            Exception ex,
            HttpServletRequest request
    ) {
        ErrorResponse body = ErrorResponse.of(
                HttpStatus.FORBIDDEN.value(),
                "Access denied",
                ExceptionDomainZone.AUTH.format(1003),
                Map.of("reason", ex.getClass().getSimpleName()),
                request.getRequestURI()
        );
        log.warn("Access denied path={} method={} reason={}",
                request.getRequestURI(),
                request.getMethod(),
                ex.getClass().getSimpleName());
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(body);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<@NonNull ErrorResponse> handleGenericException(Exception ex, HttpServletRequest request) {
        ErrorResponse body = ErrorResponse.of(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "Internal server error",
                ExceptionDomainZone.SYSTEM.format(9000),
                Map.of("reason", ex.getClass().getSimpleName()),
                request.getRequestURI()
        );
        log.error("Unhandled exception path={} method={} type={} message={}",
                request.getRequestURI(),
                request.getMethod(),
                ex.getClass().getName(),
                ex.getMessage(),
                ex
        );
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }

    private void logAppException(BaseAppException ex, HttpServletRequest request) {
        String message = "App exception priority={} code={} status={} path={} method={} message={} details={}";
        ExceptionPriority priority = ex.getPriority();
        if (priority == ExceptionPriority.LOW || priority == ExceptionPriority.MEDIUM) {
            log.warn(message, priority, ex.getFormattedCode(), ex.getHttpStatus().value(),
                    request.getRequestURI(), request.getMethod(), ex.getMessage(), ex.getDetails());
            return;
        }
        if (priority == ExceptionPriority.HIGH) {
            log.error(message, priority, ex.getFormattedCode(), ex.getHttpStatus().value(),
                    request.getRequestURI(), request.getMethod(), ex.getMessage(), ex.getDetails());
            return;
        }
        log.error(message, priority, ex.getFormattedCode(), ex.getHttpStatus().value(),
                request.getRequestURI(), request.getMethod(), ex.getMessage(), ex.getDetails(), ex);
    }
}
