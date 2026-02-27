package com.avryahov.bankcardsapi.repository.specification.card;

import com.avryahov.bankcardsapi.domain.dto.request.cards.CardFilterRequest;
import com.avryahov.bankcardsapi.domain.enums.CardSortField;
import com.avryahov.bankcardsapi.domain.enums.SortDirection;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

public final class CardPageableFactory {

    private CardPageableFactory() {
    }

    public static Pageable fromRequest(CardFilterRequest request) {
        int pageNumber = request == null ? 0 : request.getPageNumber();
        int pageSize = request == null ? 10 : request.getPageSize();
        CardSortField sortField = request == null ? CardSortField.CREATED_AT : request.getSortBy();
        SortDirection sortDirection = request == null ? SortDirection.DESC : request.getSortDirection();

        Sort.Direction direction = sortDirection == SortDirection.ASC ? Sort.Direction.ASC : Sort.Direction.DESC;
        return PageRequest.of(pageNumber, pageSize, Sort.by(direction, resolveProperty(sortField)));
    }

    private static String resolveProperty(CardSortField field) {
        if (field == null) {
            return "createdAt";
        }
        return switch (field) {
            case BALANCE -> "balance";
            case CREATED_AT -> "createdAt";
            case UPDATED_AT -> "updatedAt";
            case STATUS -> "status";
        };
    }
}
