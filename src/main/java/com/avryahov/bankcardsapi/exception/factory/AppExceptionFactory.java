package com.avryahov.bankcardsapi.exception.factory;

import com.avryahov.bankcardsapi.exception.base.AppExceptionBuilder;
import com.avryahov.bankcardsapi.exception.base.BaseAppException;
import com.avryahov.bankcardsapi.exception.base.ExceptionDomainZone;
import com.avryahov.bankcardsapi.exception.base.ExceptionPriority;
import com.avryahov.bankcardsapi.exception.domain.AuthenticationFailedException;
import com.avryahov.bankcardsapi.exception.domain.CardNotFoundException;
import com.avryahov.bankcardsapi.exception.domain.DomainValidationException;
import com.avryahov.bankcardsapi.exception.domain.UserNotFoundException;
import com.avryahov.bankcardsapi.exception.domain.UserNotOwnCardException;
import org.springframework.http.HttpStatus;

import java.util.Map;

public final class AppExceptionFactory {

    private AppExceptionFactory() {
    }

    public static CardNotFoundException cardNotFound(Long cardId) {
        return new CardNotFoundException(cardId);
    }

    public static UserNotOwnCardException userNotOwnCard(Long userId, Long cardId) {
        return new UserNotOwnCardException(userId, cardId);
    }

    public static UserNotFoundException userNotFound(String email) {
        return new UserNotFoundException(email);
    }

    public static AuthenticationFailedException authFailed() {
        return new AuthenticationFailedException();
    }

    public static DomainValidationException validation(String message, Map<String, String> details) {
        return new DomainValidationException(message, details);
    }

    public static BaseAppException internal(String message, Throwable cause) {
        return AppExceptionBuilder.builder()
                .code(9001)
                .domain(ExceptionDomainZone.SYSTEM)
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .priority(ExceptionPriority.CRITICAL)
                .message(message)
                .cause(cause)
                .build();
    }
}
