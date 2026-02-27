package com.avryahov.bankcardsapi.domain.dto.request.cards;

import com.avryahov.bankcardsapi.domain.enums.CardStatus;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Future;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.lang.Nullable;

import java.time.LocalDate;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(title = "[Cards] Запрос обновления")
public class CardUpdateRequest {

    @JsonProperty("status")
    @Nullable
    @Schema(description = "Новый статус карты")
    private CardStatus status;

    @JsonProperty("expiryDate")
    @Nullable
    @Future
    @Schema(description = "Новая дата истечения срока карты", example = "2030-12-31")
    private LocalDate expiryDate;
}
