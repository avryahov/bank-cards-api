package com.avryahov.bankcardsapi.domain.dto.response.cards;

import com.avryahov.bankcardsapi.domain.dto.response.users.UserBriefResponse;
import com.avryahov.bankcardsapi.domain.enums.CardStatus;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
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
@Schema(title = "[Cards] Полные данные карты")
public class CardResponse {

    @JsonProperty("maskedCardNumber")
    @Schema(description = "Маскированный номер карты", example = "**** **** **** 1234")
    private String maskedCardNumber;

    @JsonProperty("balance")
    @Schema(description = "Текущий баланс карты", example = "1200.50")
    private BigDecimal balance;

    @JsonProperty("expiryDate")
    @Schema(description = "Дата истечения срока карты", example = "2030-12-31")
    private LocalDate expiryDate;

    @JsonProperty("status")
    @Schema(description = "Статус карты")
    private CardStatus status;

    @JsonProperty("owner")
    @Schema(description = "Краткая информация о владельце")
    private UserBriefResponse owner;
}
