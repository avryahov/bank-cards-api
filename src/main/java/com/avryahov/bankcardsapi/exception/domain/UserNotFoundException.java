package com.avryahov.bankcardsapi.exception.domain;

import com.avryahov.bankcardsapi.exception.base.BaseAppException;
import com.avryahov.bankcardsapi.exception.base.ExceptionDomainZone;
import com.avryahov.bankcardsapi.exception.base.ExceptionPriority;
import org.springframework.http.HttpStatus;

import java.util.Map;

public class UserNotFoundException extends BaseAppException {

    public static final int CODE = 2001;

    public UserNotFoundException(String email) {
        super(
                CODE,
                ExceptionDomainZone.USER,
                HttpStatus.NOT_FOUND,
                ExceptionPriority.MEDIUM,
                "User not found: " + email,
                Map.of("email", email)
        );
    }
}
