package com.avryahov.bankcardsapi.domain.dto.request.cards;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
@Schema(title = "[Cards] Запрос создания")
public class CardCreateRequest {

    @JsonProperty("ownerEmail")
    @Email
    @NotBlank
    @Schema(description = "Email владельца карты", example = "ivan.ivanov@example.com")
    private String ownerEmail;

    @JsonProperty("initialBalance")
    @NotNull
    @DecimalMin("0")
    @Schema(description = "Начальный баланс", example = "1000.00")
    private BigDecimal initialBalance;

    @JsonProperty("expiryDate")
    @NotNull
    @Future
    @Schema(description = "Дата истечения срока карты", example = "2030-12-31")
    private LocalDate expiryDate;
}
