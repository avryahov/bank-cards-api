package com.avryahov.bankcardsapi.controller;

import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.avryahov.bankcardsapi.domain.dto.request.auth.LoginRequest;
import com.avryahov.bankcardsapi.domain.dto.request.auth.RegisterRequest;
import com.avryahov.bankcardsapi.domain.dto.response.auth.JwtResponse;
import com.avryahov.bankcardsapi.service.IAuthService;
import com.avryahov.bankcardsapi.testsupport.TestApiPaths;
import com.avryahov.bankcardsapi.testsupport.TestConstants;
import com.avryahov.bankcardsapi.testsupport.TestDataFactory;
import com.avryahov.bankcardsapi.testsupport.TestObjectMapperFactory;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(SpringExtension.class)
class AuthControllerTest {

    private MockMvc mockMvc;

    private IAuthService authService;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        authService = mock(IAuthService.class);
        objectMapper = TestObjectMapperFactory.create();
        AuthController controller = new AuthController(authService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setMessageConverters(new MappingJackson2HttpMessageConverter(objectMapper))
                .build();
    }

    @Test
    void registerShouldReturnCreatedWrapper() throws Exception {
        RegisterRequest request = TestDataFactory.registerRequest("ivan@example.com");

        JwtResponse response = TestDataFactory.jwtResponse("token-1");
        when(authService.register(any(RegisterRequest.class))).thenReturn(response);

        mockMvc.perform(
                        post(TestApiPaths.AUTH_REGISTER)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code", is(201)))
                .andExpect(jsonPath("$.message", is("Created")))
                .andExpect(jsonPath("$.body.accessToken", is("token-1")))
                .andExpect(jsonPath("$.body.tokenType", is("Bearer")));

        verify(authService).register(any(RegisterRequest.class));
    }

    @Test
    void loginShouldReturnOkWrapper() throws Exception {
        LoginRequest request = TestDataFactory.loginRequest("ivan@example.com", TestConstants.PASSWORD);

        JwtResponse response = TestDataFactory.jwtResponse("token-2");
        when(authService.login(any(LoginRequest.class))).thenReturn(response);

        mockMvc.perform(
                        post(TestApiPaths.AUTH_LOGIN)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code", is(200)))
                .andExpect(jsonPath("$.message", is("OK")))
                .andExpect(jsonPath("$.body.accessToken", is("token-2")));

        verify(authService).login(any(LoginRequest.class));
    }
}
