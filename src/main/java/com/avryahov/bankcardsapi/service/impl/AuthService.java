package com.avryahov.bankcardsapi.service.impl;

import com.avryahov.bankcardsapi.domain.dto.request.auth.LoginRequest;
import com.avryahov.bankcardsapi.domain.dto.request.auth.RegisterRequest;
import com.avryahov.bankcardsapi.domain.dto.response.auth.JwtResponse;
import com.avryahov.bankcardsapi.domain.entity.UserEntity;
import com.avryahov.bankcardsapi.exception.factory.AppExceptionFactory;
import com.avryahov.bankcardsapi.properties.auth.JwtProperties;
import com.avryahov.bankcardsapi.repository.user.UserRepository;
import com.avryahov.bankcardsapi.service.IAuthService;
import com.avryahov.bankcardsapi.service.mapper.manual.catalog.ManualMapperCatalog;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthService implements IAuthService {

    private final UserRepository userRepository;
    private final ManualMapperCatalog mapperCatalog;
    private final JwtProperties jwtProperties;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    @Transactional
    public JwtResponse register(RegisterRequest request) {
        if (request == null) {
            throw AppExceptionFactory.validation(
                    "Registration request is required",
                    Map.of("request", "must not be null")
            );
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw AppExceptionFactory.validation(
                    "User with email already exists",
                    Map.of("email", request.getEmail())
            );
        }
        String passwordHash = passwordEncoder.encode(request.getPassword());
        UserEntity user = mapperCatalog.userMapper().fromRegisterRequest(request, passwordHash);
        UserEntity saved = userRepository.save(user);
        return buildJwt(saved);
    }

    @Override
    public JwtResponse login(LoginRequest request) {
        if (request == null) {
            throw AppExceptionFactory.authFailed();
        }
        UserEntity user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(AppExceptionFactory::authFailed);
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw AppExceptionFactory.authFailed();
        }
        return buildJwt(user);
    }

    private JwtResponse buildJwt(UserEntity user) {
        long now = System.currentTimeMillis();
        Date issuedAt = new Date(now);
        Date expiresAt = new Date(now + jwtProperties.getExpiration());

        String token = Jwts.builder()
                .setSubject(String.valueOf(user.getId()))
                .setIssuedAt(issuedAt)
                .setExpiration(expiresAt)
                .claim("email", user.getEmail())
                .claim("role", user.getRole().name())
                .signWith(
                        SignatureAlgorithm.HS256,
                        jwtProperties.getSecret().getBytes(StandardCharsets.UTF_8)
                )
                .compact();

        JwtResponse response = new JwtResponse();
        response.setAccessToken(token);
        response.setTokenType(jwtProperties.getPrefix());
        response.setExpiresIn(jwtProperties.getExpiration() / 1000);
        return response;
    }
}
