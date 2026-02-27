package com.avryahov.bankcardsapi.exception.domain;

import com.avryahov.bankcardsapi.exception.base.BaseAppException;
import com.avryahov.bankcardsapi.exception.base.ExceptionDomainZone;
import com.avryahov.bankcardsapi.exception.base.ExceptionPriority;
import org.springframework.http.HttpStatus;

import java.util.Map;

public class UserNotOwnCardException extends BaseAppException {

    public static final int CODE = 3002;

    public UserNotOwnCardException(Long userId, Long cardId) {
        super(
                CODE,
                ExceptionDomainZone.CARD,
                HttpStatus.FORBIDDEN,
                ExceptionPriority.HIGH,
                "User does not own this card",
                Map.of(
                        "userId", String.valueOf(userId),
                        "cardId", String.valueOf(cardId)
                )
        );
    }
}
