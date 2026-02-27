package com.avryahov.bankcardsapi.service;

import com.avryahov.bankcardsapi.domain.dto.request.auth.LoginRequest;
import com.avryahov.bankcardsapi.domain.dto.request.auth.RegisterRequest;
import com.avryahov.bankcardsapi.domain.dto.response.auth.JwtResponse;

public interface IAuthService {

    JwtResponse register(RegisterRequest request);

    JwtResponse login(LoginRequest request);
}
