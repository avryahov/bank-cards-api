package com.avryahov.bankcardsapi.service.mapper.manual.card;

import com.avryahov.bankcardsapi.domain.dto.request.cards.CardCreateRequest;
import com.avryahov.bankcardsapi.domain.dto.request.cards.CardUpdateRequest;
import com.avryahov.bankcardsapi.domain.dto.response.cards.CardCollectionResponse;
import com.avryahov.bankcardsapi.domain.dto.response.cards.CardResponse;
import com.avryahov.bankcardsapi.domain.dto.response.common.PaginationMeta;
import com.avryahov.bankcardsapi.domain.entity.CardEntity;
import com.avryahov.bankcardsapi.domain.entity.UserEntity;
import com.avryahov.bankcardsapi.domain.enums.CardStatus;
import com.avryahov.bankcardsapi.service.mapper.manual.base.AbstractEntityDtoMapper;
import com.avryahov.bankcardsapi.service.mapper.manual.user.UserManualMapper;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class CardManualMapperImpl extends AbstractEntityDtoMapper<CardEntity, CardResponse> implements CardManualMapper {

    private final UserManualMapper userManualMapper;

    public CardManualMapperImpl(UserManualMapper userManualMapper) {
        this.userManualMapper = userManualMapper;
    }

    @Override
    protected CardResponse mapToDto(CardEntity entity) {
        CardResponse dto = new CardResponse();
        dto.setMaskedCardNumber(entity.getMaskedCardNumber());
        dto.setBalance(entity.getBalance());
        dto.setExpiryDate(entity.getExpiryDate());
        dto.setStatus(entity.getStatus());
        dto.setOwner(userManualMapper.toBriefDto(entity.getOwner()));
        return dto;
    }

    @Override
    protected CardEntity mapToEntity(CardResponse dto) {
        CardEntity entity = new CardEntity();
        entity.setCardNumber(dto.getMaskedCardNumber());
        entity.setBalance(dto.getBalance());
        entity.setExpiryDate(dto.getExpiryDate());
        entity.setStatus(dto.getStatus());
        return entity;
    }

    @Override
    public CardEntity fromCreateRequest(CardCreateRequest request, UserEntity owner, String cardNumber) {
        if (request == null) {
            return null;
        }

        CardEntity entity = new CardEntity();
        entity.setCardNumber(cardNumber);
        entity.setBalance(defaultBalance(request.getInitialBalance()));
        entity.setExpiryDate(request.getExpiryDate());
        entity.setStatus(CardStatus.ACTIVE);
        entity.setOwner(owner);
        return entity;
    }

    @Override
    public void mergeUpdateRequest(CardEntity entity, CardUpdateRequest request) {
        if (entity == null || request == null) {
            return;
        }

        if (request.getStatus() != null) {
            entity.setStatus(request.getStatus());
        }
        if (request.getExpiryDate() != null) {
            entity.setExpiryDate(request.getExpiryDate());
        }
    }

    @Override
    public CardCollectionResponse toCollection(List<CardEntity> cards, PaginationMeta meta) {
        CardCollectionResponse response = new CardCollectionResponse();
        response.setItems(toDtoList(cards));
        response.setMeta(meta);
        return response;
    }

    private BigDecimal defaultBalance(BigDecimal balance) {
        return balance == null ? BigDecimal.ZERO : balance;
    }
}
