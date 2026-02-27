package com.avryahov.bankcardsapi.service.helper.card.validation.rules;

import com.avryahov.bankcardsapi.domain.entity.CardEntity;
import com.avryahov.bankcardsapi.domain.enums.CardStatus;
import com.avryahov.bankcardsapi.exception.factory.AppExceptionFactory;
import com.avryahov.bankcardsapi.service.helper.card.validation.TransferValidationContext;
import com.avryahov.bankcardsapi.service.helper.card.validation.TransferValidationPhase;
import com.avryahov.bankcardsapi.service.helper.card.validation.TransferValidationRule;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class ActiveStatusTransferValidationRule implements TransferValidationRule {

    private static final String RULE_NAME = "active_status";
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
        return TransferValidationPhase.POST_LOCK;
    }

    @Override
    public int getOrder() {
        return 20;
    }

    @Override
    public void validate(TransferValidationContext context) {
        CardEntity fromCard = context.getFromCard();
        CardEntity toCard = context.getToCard();
        if (fromCard.getStatus() != CardStatus.ACTIVE || toCard.getStatus() != CardStatus.ACTIVE) {
            throw AppExceptionFactory.validation(
                    "Transfers are allowed only between active cards",
                    Map.of("fromStatus", fromCard.getStatus().name(), "toStatus", toCard.getStatus().name())
            );
        }
    }
}
