package com.avryahov.bankcardsapi.domain.dto.request.cards;

import com.avryahov.bankcardsapi.domain.enums.CardSortField;
import com.avryahov.bankcardsapi.domain.enums.SortDirection;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(title = "[Cards] Полный запрос списка (Фильтры + Пагинация)")
public class CardFilterRequest {

    @JsonProperty("filters")
    @Valid
    @Builder.Default
    @Schema(description = "Объект фильтров")
    private CardFiltersDto filters = new CardFiltersDto();

    @JsonProperty("pageNumber")
    @Min(0)
    @Builder.Default
    @Schema(description = "Номер страницы", example = "0")
    private int pageNumber = 0;

    @JsonProperty("pageSize")
    @Min(1)
    @Max(100)
    @Builder.Default
    @Schema(description = "Размер страницы", example = "10")
    private int pageSize = 10;

    @JsonProperty("sortBy")
    @Builder.Default
    @Schema(description = "Поле сортировки")
    private CardSortField sortBy = CardSortField.CREATED_AT;

    @JsonProperty("sortDirection")
    @Builder.Default
    @Schema(description = "Направление сортировки")
    private SortDirection sortDirection = SortDirection.DESC;
}
