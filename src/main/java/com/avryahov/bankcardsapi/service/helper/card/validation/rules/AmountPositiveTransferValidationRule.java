package com.avryahov.bankcardsapi.service.helper.card.validation.rules;

import com.avryahov.bankcardsapi.exception.factory.AppExceptionFactory;
import com.avryahov.bankcardsapi.service.helper.card.validation.TransferValidationContext;
import com.avryahov.bankcardsapi.service.helper.card.validation.TransferValidationPhase;
import com.avryahov.bankcardsapi.service.helper.card.validation.TransferValidationRule;
import java.math.BigDecimal;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class AmountPositiveTransferValidationRule implements TransferValidationRule {

    private static final String RULE_NAME = "amount_positive";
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
        return 10;
    }

    @Override
    public void validate(TransferValidationContext context) {
        BigDecimal amount = context.getAmount();
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw AppExceptionFactory.validation(
                    "Transfer amount must be greater than zero",
                    Map.of("amount", amount == null ? "null" : amount.toPlainString())
            );
        }
    }
}
