package com.avryahov.bankcardsapi.exception.domain;

import com.avryahov.bankcardsapi.exception.base.BaseAppException;
import com.avryahov.bankcardsapi.exception.base.ExceptionDomainZone;
import com.avryahov.bankcardsapi.exception.base.ExceptionPriority;
import org.springframework.http.HttpStatus;

import java.util.Collections;

public class AuthenticationFailedException extends BaseAppException {

    public static final int CODE = 1001;

    public AuthenticationFailedException() {
        super(
                CODE,
                ExceptionDomainZone.AUTH,
                HttpStatus.UNAUTHORIZED,
                ExceptionPriority.HIGH,
                "Invalid credentials",
                Collections.emptyMap()
        );
    }
}
