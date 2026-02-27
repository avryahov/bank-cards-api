package com.avryahov.bankcardsapi.service.helper.card.validation.rules;

import com.avryahov.bankcardsapi.exception.factory.AppExceptionFactory;
import com.avryahov.bankcardsapi.service.helper.card.validation.TransferValidationContext;
import com.avryahov.bankcardsapi.service.helper.card.validation.TransferValidationPhase;
import com.avryahov.bankcardsapi.service.helper.card.validation.TransferValidationRule;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class DifferentCardsTransferValidationRule implements TransferValidationRule {

    private static final String RULE_NAME = "different_cards";
    private static final int RULE_VERSION = 1;

    @Override
    public String getRuleName() {
        return RULE_NAME;
    }

    @Override
    public int getRuleVersion() {
        return RULE_VERSION;
    }

    @Override
    public TransferValidationPhase getPhase() {
        return TransferValidationPhase.PRE_LOCK;
    }

    @Override
    public int getOrder() {
        return 20;
    }

    @Override
    public void validate(TransferValidationContext context) {
        Long fromCardId = context.getFromCardId();
        Long toCardId = context.getToCardId();
        if (fromCardId == null || toCardId == null) {
            throw AppExceptionFactory.validation(
                    "Both source and destination card ids are required",
                    Map.of(
                            "fromCardId", String.valueOf(fromCardId),
                            "toCardId", String.valueOf(toCardId)
                    )
            );
        }
        if (fromCardId.equals(toCardId)) {
            throw AppExceptionFactory.validation(
                    "Source and destination cards must be different",
                    Map.of("cardId", String.valueOf(fromCardId))
            );
        }
    }
}
