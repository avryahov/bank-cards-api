package com.avryahov.bankcardsapi.service;

import com.avryahov.bankcardsapi.domain.dto.request.cards.CardCreateRequest;
import com.avryahov.bankcardsapi.domain.dto.request.cards.CardFilterRequest;
import com.avryahov.bankcardsapi.domain.dto.request.cards.CardUpdateRequest;
import com.avryahov.bankcardsapi.domain.dto.response.cards.CardCollectionResponse;
import com.avryahov.bankcardsapi.domain.dto.response.cards.CardResponse;
import java.math.BigDecimal;

public interface ICardService {

    CardResponse createCard(CardCreateRequest request);

    CardResponse getCardById(Long cardId);

    CardResponse getCardByIdForUser(Long userId, Long cardId);

    CardCollectionResponse getCards(CardFilterRequest request);

    CardCollectionResponse getCardsForUser(Long userId, CardFilterRequest request);

    CardResponse updateCardForUser(Long userId, Long cardId, CardUpdateRequest request);

    CardResponse blockCardForUser(Long userId, Long cardId);

    void transferBetweenOwnCards(Long userId, Long fromCardId, Long toCardId, BigDecimal amount);
}
