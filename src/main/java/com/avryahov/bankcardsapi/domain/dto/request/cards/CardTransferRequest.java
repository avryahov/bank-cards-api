package com.avryahov.bankcardsapi.domain.dto.request.cards;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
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
@Schema(title = "[Cards] Запрос перевода между своими картами")
public class CardTransferRequest {

    @JsonProperty("fromCardId")
    @NotNull
    @Schema(description = "Идентификатор карты-источника", example = "1")
    private Long fromCardId;

    @JsonProperty("toCardId")
    @NotNull
    @Schema(description = "Идентификатор карты-получателя", example = "2")
    private Long toCardId;

    @JsonProperty("amount")
    @NotNull
    @DecimalMin("0.01")
    @Schema(description = "Сумма перевода", example = "100.00")
    private BigDecimal amount;
}
