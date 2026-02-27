package com.avryahov.bankcardsapi.exception.domain;

import com.avryahov.bankcardsapi.exception.base.BaseAppException;
import com.avryahov.bankcardsapi.exception.base.ExceptionDomainZone;
import com.avryahov.bankcardsapi.exception.base.ExceptionPriority;
import org.springframework.http.HttpStatus;

import java.util.Map;

public class DomainValidationException extends BaseAppException {

    public static final int CODE = 4001;

    public DomainValidationException(String message, Map<String, String> details) {
        super(
                CODE,
                ExceptionDomainZone.VALIDATION,
                HttpStatus.BAD_REQUEST,
                ExceptionPriority.LOW,
                message,
                details
        );
    }
}
