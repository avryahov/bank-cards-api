package com.avryahov.bankcardsapi.service.helper.card;

import com.avryahov.bankcardsapi.domain.entity.CardEntity;
import com.avryahov.bankcardsapi.exception.factory.AppExceptionFactory;
import org.springframework.stereotype.Component;

@Component
public class CardOwnershipHelper {

    public void validateOwnership(Long userId, CardEntity card) {
        if (userId == null || card.getOwner() == null || card.getOwner().getId() == null) {
            throw AppExceptionFactory.userNotOwnCard(userId, card.getId());
        }
        if (!userId.equals(card.getOwner().getId())) {
            throw AppExceptionFactory.userNotOwnCard(userId, card.getId());
        }
    }
}
