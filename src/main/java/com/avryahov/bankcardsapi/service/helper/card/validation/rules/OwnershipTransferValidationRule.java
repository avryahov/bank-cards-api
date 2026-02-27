package com.avryahov.bankcardsapi.service.helper.card.validation.rules;

import com.avryahov.bankcardsapi.service.helper.card.CardOwnershipHelper;
import com.avryahov.bankcardsapi.service.helper.card.validation.TransferValidationContext;
import com.avryahov.bankcardsapi.service.helper.card.validation.TransferValidationPhase;
import com.avryahov.bankcardsapi.service.helper.card.validation.TransferValidationRule;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OwnershipTransferValidationRule implements TransferValidationRule {

    private static final String RULE_NAME = "ownership";
    private static final int RULE_VERSION = 1;

    private final CardOwnershipHelper cardOwnershipHelper;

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
        return 10;
    }

    @Override
    public void validate(TransferValidationContext context) {
        cardOwnershipHelper.validateOwnership(context.getUserId(), context.getFromCard());
        cardOwnershipHelper.validateOwnership(context.getUserId(), context.getToCard());
    }
}
