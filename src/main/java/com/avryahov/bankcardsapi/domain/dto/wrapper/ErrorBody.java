package com.avryahov.bankcardsapi.domain.dto.wrapper;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Map;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(title = "[Wrapper] Тело ошибки")
public class ErrorBody {

    @JsonProperty("errorCode")
    @Schema(description = "Машиночитаемый код ошибки", example = "BAD_REQUEST")
    private String errorCode;

    @JsonProperty("validationErrors")
    @Schema(description = "Ошибки валидации по полям")
    private Map<String, String> validationErrors;

    @JsonProperty("path")
    @Schema(description = "Путь запроса", example = "/api/cards")
    private String path;

    @JsonProperty("timestamp")
    @Schema(description = "Время формирования ошибки")
    private LocalDateTime timestamp;
}
