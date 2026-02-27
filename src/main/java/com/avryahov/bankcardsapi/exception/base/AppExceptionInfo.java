package com.avryahov.bankcardsapi.exception.base;

import org.springframework.http.HttpStatus;

import java.util.Map;

public interface AppExceptionInfo {

    int getCode();

    ExceptionDomainZone getDomainZone();

    HttpStatus getHttpStatus();

    ExceptionPriority getPriority();

    Map<String, String> getDetails();

    default String getFormattedCode() {
        return getDomainZone().format(getCode());
    }
}
