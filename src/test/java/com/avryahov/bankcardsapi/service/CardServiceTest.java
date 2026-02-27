package com.avryahov.bankcardsapi.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.avryahov.bankcardsapi.domain.dto.request.cards.CardCreateRequest;
import com.avryahov.bankcardsapi.domain.dto.request.cards.CardFilterRequest;
import com.avryahov.bankcardsapi.domain.dto.request.cards.CardUpdateRequest;
import com.avryahov.bankcardsapi.domain.dto.response.cards.CardCollectionResponse;
import com.avryahov.bankcardsapi.domain.dto.response.cards.CardResponse;
import com.avryahov.bankcardsapi.domain.dto.response.common.PaginationMeta;
import com.avryahov.bankcardsapi.domain.entity.CardEntity;
import com.avryahov.bankcardsapi.domain.entity.UserEntity;
import com.avryahov.bankcardsapi.domain.enums.CardStatus;
import com.avryahov.bankcardsapi.repository.card.CardRepository;
import com.avryahov.bankcardsapi.repository.user.UserRepository;
import com.avryahov.bankcardsapi.service.helper.card.CardNumberGenerator;
import com.avryahov.bankcardsapi.service.helper.card.CardOwnershipHelper;
import com.avryahov.bankcardsapi.service.helper.card.CardPaginationHelper;
import com.avryahov.bankcardsapi.service.helper.card.CardTransferHelper;
import com.avryahov.bankcardsapi.service.impl.CardService;
import com.avryahov.bankcardsapi.service.mapper.manual.card.CardManualMapper;
import com.avryahov.bankcardsapi.service.mapper.manual.catalog.ManualMapperCatalog;
import com.avryahov.bankcardsapi.testsupport.TestConstants;
import com.avryahov.bankcardsapi.testsupport.TestDataFactory;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

@ExtendWith(MockitoExtension.class)
class CardServiceTest {

    @Mock
    private CardRepository cardRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ManualMapperCatalog mapperCatalog;

    @Mock
    private CardManualMapper cardManualMapper;

    @Mock
    private CardOwnershipHelper cardOwnershipHelper;

    @Mock
    private CardNumberGenerator cardNumberGenerator;

    @Mock
    private CardPaginationHelper cardPaginationHelper;

    @Mock
    private CardTransferHelper cardTransferHelper;

    private CardService cardService;

    @BeforeEach
    void setUp() {
        cardService = new CardService(
                cardRepository,
                userRepository,
                mapperCatalog,
                cardOwnershipHelper,
                cardNumberGenerator,
                cardPaginationHelper,
                cardTransferHelper
        );
        lenient().when(mapperCatalog.cardMapper()).thenReturn(cardManualMapper);
    }

    @Test
    void createCardShouldGenerateNumberAndPersist() {
        CardCreateRequest request = TestDataFactory.cardCreateRequest(
                TestConstants.USER_EMAIL,
                new BigDecimal("100"),
                LocalDate.now().plusYears(1)
        );

        UserEntity owner = new UserEntity();
        owner.setId(7L);
        CardEntity toSave = new CardEntity();
        CardEntity saved = new CardEntity();
        CardResponse expected = new CardResponse();

        when(userRepository.findByEmail(TestConstants.USER_EMAIL)).thenReturn(Optional.of(owner));
        when(cardNumberGenerator.generateUniqueCardNumber()).thenReturn("1111222233334444");
        when(cardManualMapper.fromCreateRequest(request, owner, "1111222233334444")).thenReturn(toSave);
        when(cardRepository.save(toSave)).thenReturn(saved);
        when(cardManualMapper.toDto(saved)).thenReturn(expected);

        CardResponse actual = cardService.createCard(request);

        assertSame(expected, actual);
        verify(cardRepository).save(toSave);
    }

    @Test
    void getCardByIdForUserShouldValidateOwnership() {
        CardEntity entity = new CardEntity();
        entity.setId(10L);
        CardResponse expected = new CardResponse();
        when(cardRepository.findByIdWithOwner(10L)).thenReturn(Optional.of(entity));
        when(cardManualMapper.toDto(entity)).thenReturn(expected);

        CardResponse actual = cardService.getCardByIdForUser(5L, 10L);

        verify(cardOwnershipHelper).validateOwnership(5L, entity);
        assertSame(expected, actual);
    }

    @Test
    void getCardsShouldUsePaginationHelperAndMapperCollection() {
        CardFilterRequest request = TestDataFactory.cardFilterRequest();
        CardEntity card = new CardEntity();
        Page<CardEntity> page = new PageImpl<>(java.util.List.of(card));
        PaginationMeta meta = new PaginationMeta();
        CardCollectionResponse expected = new CardCollectionResponse();

        when(cardRepository.findAllByFilter(any(CardFilterRequest.class), any(Pageable.class))).thenReturn(page);
        when(cardPaginationHelper.buildMeta(page, request)).thenReturn(meta);
        when(cardManualMapper.toCollection(page.getContent(), meta)).thenReturn(expected);

        CardCollectionResponse actual = cardService.getCards(request);

        assertSame(expected, actual);
        verify(cardPaginationHelper).buildMeta(page, request);
    }

    @Test
    void updateCardForUserShouldMergeAndPersist() {
        CardEntity entity = new CardEntity();
        entity.setId(50L);
        CardUpdateRequest request = new CardUpdateRequest();
        request.setStatus(CardStatus.BLOCKED);
        CardResponse expected = new CardResponse();

        when(cardRepository.findByIdWithOwner(50L)).thenReturn(Optional.of(entity));
        when(cardRepository.save(entity)).thenReturn(entity);
        when(cardManualMapper.toDto(entity)).thenReturn(expected);

        CardResponse actual = cardService.updateCardForUser(3L, 50L, request);

        verify(cardOwnershipHelper).validateOwnership(3L, entity);
        verify(cardManualMapper).mergeUpdateRequest(entity, request);
        assertSame(expected, actual);
    }

    @Test
    void transferBetweenOwnCardsShouldDelegateToHelper() {
        BigDecimal amount = new BigDecimal("25.00");

        cardService.transferBetweenOwnCards(2L, 10L, 11L, amount);

        verify(cardTransferHelper).transferBetweenOwnCards(2L, 10L, 11L, amount);
    }

    @Test
    void blockCardForUserShouldSetBlockedStatus() {
        CardEntity entity = new CardEntity();
        entity.setId(70L);
        entity.setStatus(CardStatus.ACTIVE);
        CardResponse expected = new CardResponse();

        when(cardRepository.findByIdWithOwner(70L)).thenReturn(Optional.of(entity));
        when(cardRepository.save(entity)).thenReturn(entity);
        when(cardManualMapper.toDto(entity)).thenReturn(expected);

        CardResponse actual = cardService.blockCardForUser(8L, 70L);

        assertEquals(CardStatus.BLOCKED, entity.getStatus());
        assertSame(expected, actual);
    }
}
