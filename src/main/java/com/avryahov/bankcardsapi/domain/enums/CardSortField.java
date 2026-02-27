package com.avryahov.bankcardsapi.domain.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum CardSortField {
    BALANCE("balance"),
    CREATED_AT("created_at"),
    UPDATED_AT("updated_at"),
    STATUS("status");

    private final String value;

    public String getSqlColumn() {
        return value;
    }
}