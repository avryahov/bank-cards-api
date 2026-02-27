package com.avryahov.bankcardsapi.domain.dto.wrapper;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
@Schema(title = "[Wrapper] Успешный ответ")
public class ApiResponse<T> {

    @JsonProperty("code")
    @Schema(description = "HTTP-код ответа", example = "200")
    private int code;

    @JsonProperty("message")
    @Schema(description = "Текстовый статус ответа", example = "OK")
    private String message;

    @JsonProperty("body")
    @Schema(description = "Полезная нагрузка ответа")
    private T body;

    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(200, "OK", data);
    }

    public static <T> ApiResponse<T> ok(T data, String message) {
        return new ApiResponse<>(200, message, data);
    }

    public static <T> ApiResponse<T> created(T data) {
        return new ApiResponse<>(201, "Created", data);
    }
}
