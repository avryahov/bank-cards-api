package com.avryahov.bankcardsapi.controller;

import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.avryahov.bankcardsapi.config.ObjectMapperConfig;
import com.avryahov.bankcardsapi.config.SecurityConfig;
import com.avryahov.bankcardsapi.domain.dto.request.auth.LoginRequest;
import com.avryahov.bankcardsapi.domain.dto.response.auth.JwtResponse;
import com.avryahov.bankcardsapi.domain.dto.response.cards.CardResponse;
import com.avryahov.bankcardsapi.domain.dto.response.users.UserBriefResponse;
import com.avryahov.bankcardsapi.domain.enums.CardStatus;
import com.avryahov.bankcardsapi.properties.auth.JwtConfigurationProperties;
import com.avryahov.bankcardsapi.properties.auth.JwtProperties;
import com.avryahov.bankcardsapi.security.JwtAuthenticationFilter;
import com.avryahov.bankcardsapi.security.JwtTokenProvider;
import com.avryahov.bankcardsapi.security.UserDetailsImpl;
import com.avryahov.bankcardsapi.security.UserDetailsServiceImpl;
import com.avryahov.bankcardsapi.service.IAuthService;
import com.avryahov.bankcardsapi.service.ICardService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest(
        classes = SecurityProtectionControllerTest.TestApplication.class,
        properties = {
                "spring.autoconfigure.exclude="
                        + "org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration,"
                        + "org.springframework.boot.data.jpa.autoconfigure.DataJpaRepositoriesAutoConfiguration,"
                        + "org.springframework.boot.hibernate.autoconfigure.HibernateJpaAutoConfiguration"
        }
)
class SecurityProtectionControllerTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private IAuthService authService;

    @Autowired
    private ICardService cardService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext)
                .apply(springSecurity())
                .build();
    }

    @Test
    void authEndpointShouldBeAccessibleWithoutToken() throws Exception {
        LoginRequest request = LoginRequest.builder()
                .email("user@example.com")
                .password("StrongPass1!")
                .build();
        when(authService.login(any(LoginRequest.class))).thenReturn(
                JwtResponse.builder().accessToken("token").tokenType("Bearer").expiresIn(60L).build()
        );

        mockMvc.perform(
                        post("/api/v1/auth/login")
                                .contentType("application/json")
                                .content(objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code", is(200)));
    }

    @Test
    void adminEndpointShouldReturnUnauthorizedWithoutToken() throws Exception {
        mockMvc.perform(get("/api/v1/cards/10"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void adminEndpointShouldReturnForbiddenForUserRole() throws Exception {
        mockMvc.perform(
                        get("/api/v1/cards/10")
                                .header("Authorization", "Bearer user-token")
                )
                .andExpect(status().isForbidden());
    }

    @Test
    void adminEndpointShouldReturnOkForAdminRole() throws Exception {
        when(cardService.getCardById(10L)).thenReturn(cardResponse());

        mockMvc.perform(
                        get("/api/v1/cards/10")
                                .header("Authorization", "Bearer admin-token")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.body.status", is("ACTIVE")));

        verify(cardService).getCardById(10L);
    }

    @Test
    void myCardEndpointShouldAllowUserRole() throws Exception {
        when(cardService.getCardByIdForUser(77L, 20L)).thenReturn(cardResponse());

        mockMvc.perform(
                        get("/api/v1/cards/my/20")
                                .header("Authorization", "Bearer user-token")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.body.owner.email", is("user@example.com")));

        verify(cardService).getCardByIdForUser(77L, 20L);
    }

    @SpringBootConfiguration
    @EnableAutoConfiguration
    @Import({ObjectMapperConfig.class, SecurityConfig.class, AuthController.class, CardController.class})
    static class TestApplication {

        @Bean
        IAuthService authService() {
            return Mockito.mock(IAuthService.class);
        }

        @Bean
        ICardService cardService() {
            return Mockito.mock(ICardService.class);
        }

        @Bean
        UserDetailsServiceImpl userDetailsService() {
            return Mockito.mock(UserDetailsServiceImpl.class);
        }

        @Bean
        JwtAuthenticationFilter jwtAuthenticationFilter() {
            JwtConfigurationProperties jwtProperties = new JwtConfigurationProperties();
            jwtProperties.setHeader("Authorization");
            jwtProperties.setPrefix("Bearer");
            return new TestJwtAuthenticationFilter(
                    Mockito.mock(JwtTokenProvider.class),
                    Mockito.mock(UserDetailsServiceImpl.class),
                    jwtProperties
            );
        }

        @Bean
        AuthenticationEntryPoint jwtAuthenticationEntryPoint() {
            return (request, response, authException) -> response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
        }

        @Bean
        AccessDeniedHandler jwtAccessDeniedHandler() {
            return (request, response, accessDeniedException) -> response.sendError(HttpServletResponse.SC_FORBIDDEN);
        }
    }

    static class TestJwtAuthenticationFilter extends JwtAuthenticationFilter {

        TestJwtAuthenticationFilter(
                JwtTokenProvider jwtTokenProvider,
                UserDetailsServiceImpl userDetailsService,
                JwtProperties jwtProperties
        ) {
            super(jwtTokenProvider, userDetailsService, jwtProperties);
        }

        @Override
        protected void doFilterInternal(
                HttpServletRequest request,
                HttpServletResponse response,
                FilterChain filterChain
        ) throws ServletException, IOException {
            String header = request.getHeader("Authorization");
            if ("Bearer admin-token".equals(header)) {
                authenticate(1L, "admin@example.com", "ROLE_ADMIN");
            } else if ("Bearer user-token".equals(header)) {
                authenticate(77L, "user@example.com", "ROLE_USER");
            } else {
                SecurityContextHolder.clearContext();
            }
            filterChain.doFilter(request, response);
        }

        private void authenticate(Long id, String email, String role) {
            UserDetailsImpl principal = new UserDetailsImpl(
                    id,
                    email,
                    "N/A",
                    List.of(new SimpleGrantedAuthority(role))
            );
            UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                    principal,
                    null,
                    principal.getAuthorities()
            );
            SecurityContextHolder.getContext().setAuthentication(authentication);
        }
    }

    private CardResponse cardResponse() {
        return CardResponse.builder()
                .maskedCardNumber("**** **** **** 1234")
                .balance(new BigDecimal("99.00"))
                .expiryDate(LocalDate.of(2030, 1, 1))
                .status(CardStatus.ACTIVE)
                .owner(UserBriefResponse.builder()
                        .firstname("Ivan")
                        .lastname("Ivanov")
                        .email("user@example.com")
                        .build())
                .build();
    }
}
