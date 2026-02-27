package com.avryahov.bankcardsapi.domain.dto.response.auth;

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
@Schema(title = "[Auth] JWT ответ")
public class JwtResponse {

    @JsonProperty("accessToken")
    @Schema(description = "JWT access token")
    private String accessToken;

    @JsonProperty("tokenType")
    @Schema(description = "Тип токена", example = "Bearer")
    private String tokenType;

    @JsonProperty("expiresIn")
    @Schema(description = "Срок действия в секундах", example = "86400")
    private long expiresIn;
}
