package com.avryahov.bankcardsapi.domain.dto.request.auth;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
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
@Schema(title = "[Auth] Запрос регистрации")
public class RegisterRequest {

    @JsonProperty("firstname")
    @NotBlank
    @Size(max = 100)
    @Schema(description = "Имя пользователя", example = "Иван")
    private String firstname;

    @JsonProperty("lastname")
    @NotBlank
    @Size(max = 100)
    @Schema(description = "Фамилия пользователя", example = "Иванов")
    private String lastname;

    @JsonProperty("email")
    @Email
    @NotBlank
    @Schema(description = "Email пользователя", example = "ivan.ivanov@example.com")
    private String email;

    @JsonProperty("password")
    @NotBlank
    @Size(min = 8, max = 128)
    @Schema(description = "Пароль", example = "StrongPassw0rd!")
    private String password;
}
