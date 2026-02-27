package com.avryahov.bankcardsapi.domain.dto.response.cards;

import com.avryahov.bankcardsapi.domain.dto.response.common.PaginationMeta;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(title = "[Cards] Коллекция карт")
public class CardCollectionResponse {

    @JsonProperty("items")
    @Schema(description = "Список карт на странице")
    private List<CardResponse> items;

    @JsonProperty("meta")
    @Schema(description = "Метаданные пагинации")
    private PaginationMeta meta;
}
