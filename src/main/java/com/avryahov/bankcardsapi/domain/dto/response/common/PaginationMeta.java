package com.avryahov.bankcardsapi.domain.dto.response.common;

import com.avryahov.bankcardsapi.domain.enums.CardSortField;
import com.avryahov.bankcardsapi.domain.enums.SortDirection;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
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
@Schema(title = "[Common] Метаданные пагинации")
public class PaginationMeta {

    @JsonProperty("pageNumber")
    @Schema(description = "Номер текущей страницы", example = "0")
    private int pageNumber;

    @JsonProperty("pageSize")
    @Schema(description = "Размер страницы", example = "10")
    private int pageSize;

    @JsonProperty("totalItems")
    @Schema(description = "Общее число элементов", example = "100")
    private long totalItems;

    @JsonProperty("totalPages")
    @Schema(description = "Общее число страниц", example = "10")
    private int totalPages;

    @JsonProperty("sortBy")
    @Schema(description = "Поле сортировки")
    private CardSortField sortBy;

    @JsonProperty("sortDirection")
    @Schema(description = "Направление сортировки")
    private SortDirection sortDirection;
}
