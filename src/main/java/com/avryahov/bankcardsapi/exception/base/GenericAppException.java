package com.avryahov.bankcardsapi.exception.base;

import org.springframework.http.HttpStatus;

import java.util.Map;

public class GenericAppException extends BaseAppException {

    public GenericAppException(
            int code,
            ExceptionDomainZone domainZone,
            HttpStatus httpStatus,
            ExceptionPriority priority,
            String message,
            Map<String, String> details
    ) {
        super(code, domainZone, httpStatus, priority, message, details);
    }

    public GenericAppException(
            int code,
            ExceptionDomainZone domainZone,
            HttpStatus httpStatus,
            ExceptionPriority priority,
            String message,
            Map<String, String> details,
            Throwable cause
    ) {
        super(code, domainZone, httpStatus, priority, message, details, cause);
    }
}
