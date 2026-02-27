package com.avryahov.bankcardsapi.domain.dto.wrapper;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Map;

@Getter
@Builder
@AllArgsConstructor
@Schema(title = "[Wrapper] Ответ об ошибке")
public class ErrorResponse {

    @JsonProperty("code")
    @Schema(description = "HTTP-код ответа", example = "400")
    private int code;

    @JsonProperty("message")
    @Schema(description = "Описание ошибки")
    private String message;

    @JsonProperty("body")
    @Schema(description = "Детальная информация об ошибке")
    private ErrorBody body;

    public static ErrorResponse of(
            int code,
            String message,
            String errorCode,
            Map<String, String> details,
            String path
    ) {
        Map<String, String> safeDetails = details == null ? Collections.emptyMap() : details;
        return build(code, message, errorCode, safeDetails, path);
    }

    private static ErrorResponse build(
            int code,
            String message,
            String errorCode,
            Map<String, String> validationErrors,
            String path
    ) {
        ErrorBody errorBody = new ErrorBody();
        errorBody.setErrorCode(errorCode);
        errorBody.setValidationErrors(validationErrors);
        errorBody.setPath(path);
        errorBody.setTimestamp(LocalDateTime.now());

        return new ErrorResponse(code, message, errorBody);
    }
}
