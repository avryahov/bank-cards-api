package com.avryahov.bankcardsapi.service.helper.card.validation;

import org.springframework.core.Ordered;

public interface TransferValidationRule extends Ordered {

    String getRuleName();

    int getRuleVersion();

    TransferValidationPhase getPhase();

    void validate(TransferValidationContext context);
}
