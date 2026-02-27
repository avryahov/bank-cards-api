package com.avryahov.bankcardsapi.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.avryahov.bankcardsapi.domain.dto.request.auth.LoginRequest;
import com.avryahov.bankcardsapi.domain.dto.request.auth.RegisterRequest;
import com.avryahov.bankcardsapi.domain.dto.response.auth.JwtResponse;
import com.avryahov.bankcardsapi.domain.entity.UserEntity;
import com.avryahov.bankcardsapi.exception.base.BaseAppException;
import com.avryahov.bankcardsapi.properties.auth.JwtProperties;
import com.avryahov.bankcardsapi.repository.user.UserRepository;
import com.avryahov.bankcardsapi.service.impl.AuthService;
import com.avryahov.bankcardsapi.service.mapper.manual.catalog.ManualMapperCatalog;
import com.avryahov.bankcardsapi.service.mapper.manual.user.UserManualMapper;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private ManualMapperCatalog mapperCatalog;

    @Mock
    private UserManualMapper userManualMapper;

    @Mock
    private JwtProperties jwtProperties;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(userRepository, mapperCatalog, jwtProperties);
        lenient().when(mapperCatalog.userMapper()).thenReturn(userManualMapper);
    }

    @Test
    void registerShouldSaveUserAndReturnJwt() {
        RegisterRequest request = RegisterRequest.builder()
                .firstname("Ivan")
                .lastname("Ivanov")
                .email("ivan@example.com")
                .password("StrongPass1!")
                .build();

        UserEntity mapped = new UserEntity();
        mapped.setEmail(request.getEmail());
        UserEntity saved = new UserEntity();
        saved.setId(42L);
        saved.setEmail(request.getEmail());

        when(userRepository.existsByEmail(request.getEmail())).thenReturn(false);
        stubJwtProperties();
        when(userManualMapper.fromRegisterRequest(any(RegisterRequest.class), any(String.class)))
                .thenReturn(mapped);
        when(userRepository.save(mapped)).thenReturn(saved);

        JwtResponse response = authService.register(request);

        ArgumentCaptor<String> hashCaptor = ArgumentCaptor.forClass(String.class);
        verify(userManualMapper).fromRegisterRequest(any(RegisterRequest.class), hashCaptor.capture());
        String hash = hashCaptor.getValue();
        assertNotNull(hash);
        assertFalse(hash.equals(request.getPassword()));
        assertTrue(new BCryptPasswordEncoder().matches(request.getPassword(), hash));

        assertNotNull(response.getAccessToken());
        assertEquals("Bearer", response.getTokenType());
        assertEquals(60L, response.getExpiresIn());
    }

    @Test
    void registerShouldThrowWhenEmailExists() {
        RegisterRequest request = RegisterRequest.builder()
                .email("dupe@example.com")
                .password("StrongPass1!")
                .build();
        when(userRepository.existsByEmail("dupe@example.com")).thenReturn(true);

        assertThrows(BaseAppException.class, () -> authService.register(request));
    }

    @Test
    void loginShouldReturnJwtWhenCredentialsAreValid() {
        String rawPassword = "StrongPass1!";
        UserEntity user = new UserEntity();
        user.setId(7L);
        user.setEmail("user@example.com");
        user.setPasswordHash(new BCryptPasswordEncoder().encode(rawPassword));

        LoginRequest request = LoginRequest.builder()
                .email("user@example.com")
                .password(rawPassword)
                .build();

        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        stubJwtProperties();

        JwtResponse response = authService.login(request);

        assertNotNull(response.getAccessToken());
        assertEquals("Bearer", response.getTokenType());
        assertEquals(60L, response.getExpiresIn());
    }

    @Test
    void loginShouldThrowWhenPasswordIsInvalid() {
        UserEntity user = new UserEntity();
        user.setEmail("user@example.com");
        user.setPasswordHash(new BCryptPasswordEncoder().encode("another-password"));

        LoginRequest request = LoginRequest.builder()
                .email("user@example.com")
                .password("wrong-password")
                .build();

        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));

        assertThrows(BaseAppException.class, () -> authService.login(request));
    }

    private void stubJwtProperties() {
        when(jwtProperties.getSecret()).thenReturn("this-secret-key-is-at-least-32-bytes-long!!");
        when(jwtProperties.getPrefix()).thenReturn("Bearer");
        when(jwtProperties.getExpiration()).thenReturn(60_000L);
    }
}
