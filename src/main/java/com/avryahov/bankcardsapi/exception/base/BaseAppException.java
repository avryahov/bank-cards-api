package com.avryahov.bankcardsapi.exception.base;

import org.springframework.http.HttpStatus;

import java.util.Collections;
import java.util.Map;
import java.util.Objects;

public abstract class BaseAppException extends RuntimeException implements AppExceptionInfo {

    private final int code;
    private final ExceptionDomainZone domainZone;
    private final HttpStatus httpStatus;
    private final ExceptionPriority priority;
    private final Map<String, String> details;

    protected BaseAppException(
            int code,
            ExceptionDomainZone domainZone,
            HttpStatus httpStatus,
            ExceptionPriority priority,
            String message,
            Map<String, String> details
    ) {
        super(message);
        this.code = code;
        this.domainZone = Objects.requireNonNull(domainZone, "domainZone is required");
        this.httpStatus = Objects.requireNonNull(httpStatus, "httpStatus is required");
        this.priority = Objects.requireNonNull(priority, "priority is required");
        this.details = details == null ? Collections.emptyMap() : Map.copyOf(details);
        validateCodeRange(code, domainZone);
    }

    protected BaseAppException(
            int code,
            ExceptionDomainZone domainZone,
            HttpStatus httpStatus,
            ExceptionPriority priority,
            String message,
            Map<String, String> details,
            Throwable cause
    ) {
        super(message, cause);
        this.code = code;
        this.domainZone = Objects.requireNonNull(domainZone, "domainZone is required");
        this.httpStatus = Objects.requireNonNull(httpStatus, "httpStatus is required");
        this.priority = Objects.requireNonNull(priority, "priority is required");
        this.details = details == null ? Collections.emptyMap() : Map.copyOf(details);
        validateCodeRange(code, domainZone);
    }

    @Override
    public int getCode() {
        return code;
    }

    @Override
    public ExceptionDomainZone getDomainZone() {
        return domainZone;
    }

    @Override
    public HttpStatus getHttpStatus() {
        return httpStatus;
    }

    @Override
    public ExceptionPriority getPriority() {
        return priority;
    }

    @Override
    public Map<String, String> getDetails() {
        return details;
    }

    private void validateCodeRange(int code, ExceptionDomainZone zone) {
        if (!zone.contains(code)) {
            throw new IllegalArgumentException("Code " + code + " out of range for " + zone.name());
        }
    }
}
