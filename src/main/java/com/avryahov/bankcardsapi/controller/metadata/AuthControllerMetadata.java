package com.avryahov.bankcardsapi.controller.metadata;

import com.avryahov.bankcardsapi.domain.dto.request.auth.LoginRequest;
import com.avryahov.bankcardsapi.domain.dto.request.auth.RegisterRequest;
import com.avryahov.bankcardsapi.domain.dto.response.auth.JwtResponse;
import com.avryahov.bankcardsapi.domain.dto.wrapper.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

public interface AuthControllerMetadata {

  String BASE_PATH = "/api/v1/auth";
  String REGISTER_PATH = "/register";
  String LOGIN_PATH = "/login";

  @PostMapping(REGISTER_PATH)
  @Operation(summary = "Регистрация пользователя")
  @io.swagger.v3.oas.annotations.responses.ApiResponse(
      responseCode = "201",
      description = "Пользователь зарегистрирован")
  ResponseEntity<ApiResponse<JwtResponse>> register(@Valid @RequestBody RegisterRequest request);

  @PostMapping(LOGIN_PATH)
  @Operation(summary = "Аутентификация пользователя")
  @io.swagger.v3.oas.annotations.responses.ApiResponse(
      responseCode = "200",
      description = "Успешная аутентификация")
  ResponseEntity<ApiResponse<JwtResponse>> login(@Valid @RequestBody LoginRequest request);
}
