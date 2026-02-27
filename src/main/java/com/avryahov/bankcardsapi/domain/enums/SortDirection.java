package com.avryahov.bankcardsapi.domain.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum SortDirection {
    ASC("По возрастанию"),
    DESC("По убыванию");

    private final String value;
}