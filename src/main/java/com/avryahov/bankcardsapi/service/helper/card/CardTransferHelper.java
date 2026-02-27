package com.avryahov.bankcardsapi.service.helper.card;

import com.avryahov.bankcardsapi.domain.entity.CardEntity;
import com.avryahov.bankcardsapi.exception.factory.AppExceptionFactory;
import com.avryahov.bankcardsapi.repository.card.CardRepository;
import com.avryahov.bankcardsapi.service.helper.card.validation.TransferValidationContext;
import com.avryahov.bankcardsapi.service.helper.card.validation.TransferValidationPhase;
import com.avryahov.bankcardsapi.service.helper.card.validation.TransferValidationStrategy;
import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CardTransferHelper {

    private final CardRepository cardRepository;
    private final TransferValidationStrategy transferValidationStrategy;

    public void transferBetweenOwnCards(Long userId, Long fromCardId, Long toCardId, BigDecimal amount) {
        TransferValidationContext preLockContext = TransferValidationContext.builder()
                .userId(userId)
                .fromCardId(fromCardId)
                .toCardId(toCardId)
                .amount(amount)
                .build();
        transferValidationStrategy.validate(preLockContext, TransferValidationPhase.PRE_LOCK);

        Long firstLockId = fromCardId < toCardId ? fromCardId : toCardId;
        Long secondLockId = fromCardId < toCardId ? toCardId : fromCardId;
        CardEntity firstLocked = cardRepository.findByIdWithOwnerForUpdate(firstLockId)
                .orElseThrow(() -> AppExceptionFactory.cardNotFound(firstLockId));
        CardEntity secondLocked = cardRepository.findByIdWithOwnerForUpdate(secondLockId)
                .orElseThrow(() -> AppExceptionFactory.cardNotFound(secondLockId));

        CardEntity fromCard = firstLockId.equals(fromCardId) ? firstLocked : secondLocked;
        CardEntity toCard = firstLockId.equals(fromCardId) ? secondLocked : firstLocked;
        TransferValidationContext postLockContext = TransferValidationContext.builder()
                .userId(userId)
                .fromCardId(fromCardId)
                .toCardId(toCardId)
                .amount(amount)
                .fromCard(fromCard)
                .toCard(toCard)
                .build();
        transferValidationStrategy.validate(postLockContext, TransferValidationPhase.POST_LOCK);

        BigDecimal currentBalance = fromCard.getBalance();
        fromCard.setBalance(currentBalance.subtract(amount));
        toCard.setBalance(toCard.getBalance().add(amount));

        cardRepository.save(fromCard);
        cardRepository.save(toCard);
    }
}
