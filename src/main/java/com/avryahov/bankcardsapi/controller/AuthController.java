package com.avryahov.bankcardsapi.controller;

import com.avryahov.bankcardsapi.controller.metadata.AuthControllerMetadata;
import com.avryahov.bankcardsapi.domain.dto.request.auth.LoginRequest;
import com.avryahov.bankcardsapi.domain.dto.request.auth.RegisterRequest;
import com.avryahov.bankcardsapi.domain.dto.response.auth.JwtResponse;
import com.avryahov.bankcardsapi.domain.dto.wrapper.ApiResponse;
import com.avryahov.bankcardsapi.service.IAuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(AuthControllerMetadata.BASE_PATH)
@RequiredArgsConstructor
public class AuthController implements AuthControllerMetadata {

    private final IAuthService authService;

    @Override
    public ResponseEntity<ApiResponse<JwtResponse>> register(@Valid @RequestBody RegisterRequest request) {
        JwtResponse response = authService.register(request);
        return ResponseEntity.status(201).body(ApiResponse.created(response));
    }

    @Override
    public ResponseEntity<ApiResponse<JwtResponse>> login(@Valid @RequestBody LoginRequest request) {
        JwtResponse response = authService.login(request);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }
}
