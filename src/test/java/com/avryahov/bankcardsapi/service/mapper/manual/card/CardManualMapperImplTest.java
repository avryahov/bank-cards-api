package com.avryahov.bankcardsapi.service.mapper.manual.card;

import com.avryahov.bankcardsapi.domain.dto.request.cards.CardCreateRequest;
import com.avryahov.bankcardsapi.domain.dto.request.cards.CardUpdateRequest;
import com.avryahov.bankcardsapi.domain.dto.response.cards.CardCollectionResponse;
import com.avryahov.bankcardsapi.domain.dto.response.cards.CardResponse;
import com.avryahov.bankcardsapi.domain.dto.response.common.PaginationMeta;
import com.avryahov.bankcardsapi.domain.entity.CardEntity;
import com.avryahov.bankcardsapi.domain.entity.UserEntity;
import com.avryahov.bankcardsapi.domain.enums.CardSortField;
import com.avryahov.bankcardsapi.domain.enums.CardStatus;
import com.avryahov.bankcardsapi.domain.enums.SortDirection;
import com.avryahov.bankcardsapi.service.mapper.manual.user.UserManualMapperImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CardManualMapperImplTest {

    private CardManualMapperImpl mapper;

    @BeforeEach
    void setUp() {
        mapper = new CardManualMapperImpl(new UserManualMapperImpl());
    }

    @Test
    void toDto_shouldMapCardAndOwnerFields() {
        UserEntity owner = new UserEntity();
        owner.setFirstname("Ivan");
        owner.setLastname("Ivanov");
        owner.setEmail("ivan@example.com");

        CardEntity entity = new CardEntity();
        entity.setCardNumber("1234567890123456");
        entity.setBalance(new BigDecimal("1500.75"));
        entity.setExpiryDate(LocalDate.of(2030, 12, 31));
        entity.setStatus(CardStatus.ACTIVE);
        entity.setOwner(owner);

        CardResponse dto = mapper.toDto(entity);

        assertNotNull(dto);
        assertEquals("**** **** **** 3456", dto.getMaskedCardNumber());
        assertEquals(new BigDecimal("1500.75"), dto.getBalance());
        assertEquals(LocalDate.of(2030, 12, 31), dto.getExpiryDate());
        assertEquals(CardStatus.ACTIVE, dto.getStatus());
        assertNotNull(dto.getOwner());
        assertEquals("Ivan", dto.getOwner().getFirstname());
        assertEquals("ivan@example.com", dto.getOwner().getEmail());
    }

    @Test
    void toEntity_shouldMapCardFieldsBack() {
        CardResponse dto = new CardResponse();
        dto.setMaskedCardNumber("**** **** **** 9999");
        dto.setBalance(new BigDecimal("10.00"));
        dto.setExpiryDate(LocalDate.of(2029, 1, 1));
        dto.setStatus(CardStatus.BLOCKED);

        CardEntity entity = mapper.toEntity(dto);

        assertNotNull(entity);
        assertEquals("**** **** **** 9999", entity.getCardNumber());
        assertEquals(new BigDecimal("10.00"), entity.getBalance());
        assertEquals(LocalDate.of(2029, 1, 1), entity.getExpiryDate());
        assertEquals(CardStatus.BLOCKED, entity.getStatus());
    }

    @Test
    void fromCreateRequest_shouldMapWithDefaults() {
        UserEntity owner = new UserEntity();
        owner.setEmail("owner@example.com");

        CardCreateRequest request = new CardCreateRequest();
        request.setOwnerEmail("owner@example.com");
        request.setInitialBalance(null);
        request.setExpiryDate(LocalDate.of(2031, 6, 1));

        CardEntity entity = mapper.fromCreateRequest(request, owner, "1111222233334444");

        assertNotNull(entity);
        assertEquals("1111222233334444", entity.getCardNumber());
        assertEquals(BigDecimal.ZERO, entity.getBalance());
        assertEquals(LocalDate.of(2031, 6, 1), entity.getExpiryDate());
        assertEquals(CardStatus.ACTIVE, entity.getStatus());
        assertSame(owner, entity.getOwner());
    }

    @Test
    void mergeUpdateRequest_shouldUpdateOnlyNonNullFields() {
        CardEntity entity = new CardEntity();
        entity.setStatus(CardStatus.ACTIVE);
        entity.setExpiryDate(LocalDate.of(2030, 1, 1));

        CardUpdateRequest request = new CardUpdateRequest();
        request.setStatus(CardStatus.BLOCKED);
        request.setExpiryDate(null);

        mapper.mergeUpdateRequest(entity, request);

        assertEquals(CardStatus.BLOCKED, entity.getStatus());
        assertEquals(LocalDate.of(2030, 1, 1), entity.getExpiryDate());
    }

    @Test
    void toCollection_shouldMapItemsAndMeta() {
        CardEntity first = new CardEntity();
        first.setCardNumber("1111222233334444");
        first.setBalance(new BigDecimal("1.00"));
        first.setExpiryDate(LocalDate.of(2030, 1, 1));
        first.setStatus(CardStatus.ACTIVE);
        first.setOwner(new UserEntity());

        PaginationMeta meta = new PaginationMeta();
        meta.setPageNumber(0);
        meta.setPageSize(10);
        meta.setTotalItems(1);
        meta.setTotalPages(1);
        meta.setSortBy(CardSortField.CREATED_AT);
        meta.setSortDirection(SortDirection.DESC);

        CardCollectionResponse response = mapper.toCollection(List.of(first), meta);

        assertNotNull(response);
        assertNotNull(response.getItems());
        assertEquals(1, response.getItems().size());
        assertEquals(meta, response.getMeta());
    }

    @Test
    void nullInputs_shouldBeHandledGracefully() {
        assertNull(mapper.toDto(null));
        assertNull(mapper.toEntity(null));
        assertNull(mapper.fromCreateRequest(null, new UserEntity(), "1234"));
        assertDoesNotThrow(() -> mapper.mergeUpdateRequest(null, new CardUpdateRequest()));
        assertDoesNotThrow(() -> mapper.mergeUpdateRequest(new CardEntity(), null));
    }
}
