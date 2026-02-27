package com.avryahov.bankcardsapi.domain.dto.request.cards;

import com.avryahov.bankcardsapi.domain.enums.CardStatus;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Future;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(title = "[Cards] Объект фильтров")
public class CardFiltersDto {

    @JsonProperty("status")
    @Schema(description = "Фильтр по статусу карты")
    private CardStatus status;

    @JsonProperty("minBalance")
    @DecimalMin("0")
    @Schema(description = "Минимальный баланс", example = "0")
    private BigDecimal minBalance;

    @JsonProperty("maxBalance")
    @DecimalMin("0")
    @Schema(description = "Максимальный баланс", example = "100000")
    private BigDecimal maxBalance;

    @JsonProperty("expiryDateBefore")
    @Future
    @Schema(description = "Дата истечения раньше указанной", example = "2030-12-31")
    private LocalDate expiryDateBefore;

    @AssertTrue(message = "minBalance must be less than or equal to maxBalance")
    public boolean isBalanceRangeValid() {
        if (minBalance == null || maxBalance == null) {
            return true;
        }
        return minBalance.compareTo(maxBalance) <= 0;
    }
}
