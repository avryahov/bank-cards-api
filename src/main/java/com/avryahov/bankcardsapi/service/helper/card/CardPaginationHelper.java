package com.avryahov.bankcardsapi.service.helper.card;

import com.avryahov.bankcardsapi.domain.dto.request.cards.CardFilterRequest;
import com.avryahov.bankcardsapi.domain.dto.response.common.PaginationMeta;
import com.avryahov.bankcardsapi.domain.entity.CardEntity;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

@Component
public class CardPaginationHelper {

    public PaginationMeta buildMeta(Page<CardEntity> page, CardFilterRequest request) {
        PaginationMeta meta = new PaginationMeta();
        meta.setPageNumber(page.getNumber());
        meta.setPageSize(page.getSize());
        meta.setTotalItems(page.getTotalElements());
        meta.setTotalPages(page.getTotalPages());
        if (request != null) {
            meta.setSortBy(request.getSortBy());
            meta.setSortDirection(request.getSortDirection());
        }
        return meta;
    }
}
