package com.avryahov.bankcardsapi.service.helper.card.validation;

import com.avryahov.bankcardsapi.domain.entity.CardEntity;
import java.math.BigDecimal;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class TransferValidationContext {

    private final Long userId;
    private final Long fromCardId;
    private final Long toCardId;
    private final BigDecimal amount;
    private final CardEntity fromCard;
    private final CardEntity toCard;
}
