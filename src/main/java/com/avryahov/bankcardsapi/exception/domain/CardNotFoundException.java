package com.avryahov.bankcardsapi.exception.domain;

import com.avryahov.bankcardsapi.exception.base.BaseAppException;
import com.avryahov.bankcardsapi.exception.base.ExceptionDomainZone;
import com.avryahov.bankcardsapi.exception.base.ExceptionPriority;
import org.springframework.http.HttpStatus;

import java.util.Map;

public class CardNotFoundException extends BaseAppException {

    public static final int CODE = 3001;

    public CardNotFoundException(Long cardId) {
        super(
                CODE,
                ExceptionDomainZone.CARD,
                HttpStatus.NOT_FOUND,
                ExceptionPriority.MEDIUM,
                "Card not found: " + cardId,
                Map.of("cardId", String.valueOf(cardId))
        );
    }
}
