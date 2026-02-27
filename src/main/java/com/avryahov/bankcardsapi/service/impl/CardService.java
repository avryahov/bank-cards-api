package com.avryahov.bankcardsapi.service.impl;

import com.avryahov.bankcardsapi.domain.dto.request.cards.CardCreateRequest;
import com.avryahov.bankcardsapi.domain.dto.request.cards.CardFilterRequest;
import com.avryahov.bankcardsapi.domain.dto.request.cards.CardUpdateRequest;
import com.avryahov.bankcardsapi.domain.dto.response.cards.CardCollectionResponse;
import com.avryahov.bankcardsapi.domain.dto.response.cards.CardResponse;
import com.avryahov.bankcardsapi.domain.entity.CardEntity;
import com.avryahov.bankcardsapi.domain.entity.UserEntity;
import com.avryahov.bankcardsapi.domain.enums.CardStatus;
import com.avryahov.bankcardsapi.exception.factory.AppExceptionFactory;
import com.avryahov.bankcardsapi.repository.card.CardRepository;
import com.avryahov.bankcardsapi.repository.specification.card.CardPageableFactory;
import com.avryahov.bankcardsapi.repository.user.UserRepository;
import com.avryahov.bankcardsapi.service.helper.card.CardNumberGenerator;
import com.avryahov.bankcardsapi.service.helper.card.CardOwnershipHelper;
import com.avryahov.bankcardsapi.service.helper.card.CardPaginationHelper;
import com.avryahov.bankcardsapi.service.helper.card.CardTransferHelper;
import com.avryahov.bankcardsapi.service.ICardService;
import com.avryahov.bankcardsapi.service.mapper.manual.catalog.ManualMapperCatalog;
import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CardService implements ICardService {

    private final CardRepository cardRepository;
    private final UserRepository userRepository;
    private final ManualMapperCatalog mapperCatalog;
    private final CardOwnershipHelper cardOwnershipHelper;
    private final CardNumberGenerator cardNumberGenerator;
    private final CardPaginationHelper cardPaginationHelper;
    private final CardTransferHelper cardTransferHelper;

    @Override
    @Transactional
    public CardResponse createCard(CardCreateRequest request) {
        UserEntity owner = userRepository.findByEmail(request.getOwnerEmail())
                .orElseThrow(() -> AppExceptionFactory.userNotFound(request.getOwnerEmail()));
        String cardNumber = cardNumberGenerator.generateUniqueCardNumber();
        CardEntity card = mapperCatalog.cardMapper().fromCreateRequest(request, owner, cardNumber);
        CardEntity saved = cardRepository.save(card);
        return mapperCatalog.cardMapper().toDto(saved);
    }

    @Override
    public CardResponse getCardById(Long cardId) {
        CardEntity card = cardRepository.findByIdWithOwner(cardId)
                .orElseThrow(() -> AppExceptionFactory.cardNotFound(cardId));
        return mapperCatalog.cardMapper().toDto(card);
    }

    @Override
    public CardResponse getCardByIdForUser(Long userId, Long cardId) {
        CardEntity card = cardRepository.findByIdWithOwner(cardId)
                .orElseThrow(() -> AppExceptionFactory.cardNotFound(cardId));
        cardOwnershipHelper.validateOwnership(userId, card);
        return mapperCatalog.cardMapper().toDto(card);
    }

    @Override
    public CardCollectionResponse getCards(CardFilterRequest request) {
        Pageable pageable = CardPageableFactory.fromRequest(request);
        Page<CardEntity> page = cardRepository.findAllByFilter(request, pageable);
        return mapperCatalog.cardMapper().toCollection(
                page.getContent(),
                cardPaginationHelper.buildMeta(page, request)
        );
    }

    @Override
    public CardCollectionResponse getCardsForUser(Long userId, CardFilterRequest request) {
        Pageable pageable = CardPageableFactory.fromRequest(request);
        Page<CardEntity> page = cardRepository.findAllByOwnerAndFilter(userId, request, pageable);
        return mapperCatalog.cardMapper().toCollection(
                page.getContent(),
                cardPaginationHelper.buildMeta(page, request)
        );
    }

    @Override
    @Transactional
    public CardResponse updateCardForUser(Long userId, Long cardId, CardUpdateRequest request) {
        CardEntity card = cardRepository.findByIdWithOwner(cardId)
                .orElseThrow(() -> AppExceptionFactory.cardNotFound(cardId));
        cardOwnershipHelper.validateOwnership(userId, card);
        mapperCatalog.cardMapper().mergeUpdateRequest(card, request);
        CardEntity saved = cardRepository.save(card);
        return mapperCatalog.cardMapper().toDto(saved);
    }

    @Override
    @Transactional
    public CardResponse blockCardForUser(Long userId, Long cardId) {
        CardEntity card = cardRepository.findByIdWithOwner(cardId)
                .orElseThrow(() -> AppExceptionFactory.cardNotFound(cardId));
        cardOwnershipHelper.validateOwnership(userId, card);
        card.setStatus(CardStatus.BLOCKED);
        CardEntity saved = cardRepository.save(card);
        return mapperCatalog.cardMapper().toDto(saved);
    }

    @Override
    @Transactional
    public void transferBetweenOwnCards(Long userId, Long fromCardId, Long toCardId, BigDecimal amount) {
        cardTransferHelper.transferBetweenOwnCards(userId, fromCardId, toCardId, amount);
    }
}
