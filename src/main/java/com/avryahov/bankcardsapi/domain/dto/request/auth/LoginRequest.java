package com.avryahov.bankcardsapi.domain.dto.request.auth;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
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
@Schema(title = "[Auth] Запрос логина")
public class LoginRequest {

    @JsonProperty("email")
    @Email
    @NotBlank
    @Schema(description = "Email пользователя", example = "ivan.ivanov@example.com")
    private String email;

    @JsonProperty("password")
    @NotBlank
    @Schema(description = "Пароль", example = "StrongPassw0rd!")
    private String password;
}
