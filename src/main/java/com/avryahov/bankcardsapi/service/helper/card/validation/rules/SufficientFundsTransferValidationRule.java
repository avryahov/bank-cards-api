package com.avryahov.bankcardsapi.service.helper.card.validation.rules;

import com.avryahov.bankcardsapi.domain.entity.CardEntity;
import com.avryahov.bankcardsapi.exception.factory.AppExceptionFactory;
import com.avryahov.bankcardsapi.service.helper.card.validation.TransferValidationContext;
import com.avryahov.bankcardsapi.service.helper.card.validation.TransferValidationPhase;
import com.avryahov.bankcardsapi.service.helper.card.validation.TransferValidationRule;
import java.math.BigDecimal;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class SufficientFundsTransferValidationRule implements TransferValidationRule {

    private static final String RULE_NAME = "sufficient_funds";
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
        return 30;
    }

    @Override
    public void validate(TransferValidationContext context) {
        CardEntity fromCard = context.getFromCard();
        BigDecimal amount = context.getAmount();
        BigDecimal currentBalance = fromCard.getBalance();
        if (currentBalance.compareTo(amount) < 0) {
            throw AppExceptionFactory.validation(
                    "Insufficient funds",
                    Map.of("balance", currentBalance.toPlainString(), "amount", amount.toPlainString())
            );
        }
    }
}
