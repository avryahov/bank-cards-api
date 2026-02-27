package com.avryahov.bankcardsapi.service.mapper.manual.card;

import com.avryahov.bankcardsapi.domain.dto.request.cards.CardCreateRequest;
import com.avryahov.bankcardsapi.domain.dto.request.cards.CardUpdateRequest;
import com.avryahov.bankcardsapi.domain.dto.response.cards.CardCollectionResponse;
import com.avryahov.bankcardsapi.domain.dto.response.cards.CardResponse;
import com.avryahov.bankcardsapi.domain.dto.response.common.PaginationMeta;
import com.avryahov.bankcardsapi.domain.entity.CardEntity;
import com.avryahov.bankcardsapi.domain.entity.UserEntity;
import com.avryahov.bankcardsapi.service.mapper.manual.base.EntityDtoMapper;

import java.util.List;

public interface CardManualMapper extends EntityDtoMapper<CardEntity, CardResponse> {

    CardEntity fromCreateRequest(CardCreateRequest request, UserEntity owner, String cardNumber);

    void mergeUpdateRequest(CardEntity entity, CardUpdateRequest request);

    CardCollectionResponse toCollection(List<CardEntity> cards, PaginationMeta meta);
}
