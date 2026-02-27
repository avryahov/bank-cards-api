package com.avryahov.bankcardsapi.exception.base;

import org.springframework.http.HttpStatus;

import java.util.Collections;
import java.util.Map;

public final class AppExceptionBuilder {

    private int code = 9000;
    private ExceptionDomainZone domainZone = ExceptionDomainZone.SYSTEM;
    private HttpStatus httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
    private ExceptionPriority priority = ExceptionPriority.HIGH;
    private String message = "Unexpected error";
    private Map<String, String> details = Collections.emptyMap();
    private Throwable cause;

    private AppExceptionBuilder() {
    }

    public static AppExceptionBuilder builder() {
        return new AppExceptionBuilder();
    }

    public AppExceptionBuilder code(int code) {
        this.code = code;
        return this;
    }

    public AppExceptionBuilder domain(ExceptionDomainZone domainZone) {
        this.domainZone = domainZone;
        return this;
    }

    public AppExceptionBuilder status(HttpStatus httpStatus) {
        this.httpStatus = httpStatus;
        return this;
    }

    public AppExceptionBuilder message(String message) {
        this.message = message;
        return this;
    }

    public AppExceptionBuilder priority(ExceptionPriority priority) {
        this.priority = priority;
        return this;
    }

    public AppExceptionBuilder details(Map<String, String> details) {
        this.details = details;
        return this;
    }

    public AppExceptionBuilder cause(Throwable cause) {
        this.cause = cause;
        return this;
    }

    public GenericAppException build() {
        if (cause == null) {
            return new GenericAppException(code, domainZone, httpStatus, priority, message, details);
        }
        return new GenericAppException(code, domainZone, httpStatus, priority, message, details, cause);
    }
}
