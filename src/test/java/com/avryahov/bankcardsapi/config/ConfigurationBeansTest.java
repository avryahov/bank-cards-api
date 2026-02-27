package com.avryahov.bankcardsapi.config;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.avryahov.bankcardsapi.security.JwtAuthenticationFilter;
import com.avryahov.bankcardsapi.security.UserDetailsServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.models.OpenAPI;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;

@SpringBootTest(
        classes = ConfigurationBeansTest.TestApplication.class,
        properties = {
                "spring.autoconfigure.exclude="
                        + "org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration,"
                        + "org.springframework.boot.data.jpa.autoconfigure.DataJpaRepositoriesAutoConfiguration,"
                        + "org.springframework.boot.hibernate.autoconfigure.HibernateJpaAutoConfiguration"
        }
)
class ConfigurationBeansTest {

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AuthenticationEntryPoint authenticationEntryPoint;

    @Autowired
    private AccessDeniedHandler accessDeniedHandler;

    @Autowired
    private SecurityFilterChain securityFilterChain;

    @Autowired
    private OpenAPI openAPI;

    @Test
    void shouldInitializeConfigurationBeans() {
        assertNotNull(objectMapper);
        assertNotNull(authenticationEntryPoint);
        assertNotNull(accessDeniedHandler);
        assertNotNull(securityFilterChain);
        assertNotNull(openAPI);
    }

    @SpringBootConfiguration
    @EnableAutoConfiguration
    @Import({ObjectMapperConfig.class, JwtConfig.class, SecurityConfig.class, SwaggerConfig.class})
    static class TestApplication {

        @Bean
        JwtAuthenticationFilter jwtAuthenticationFilter() {
            return Mockito.mock(JwtAuthenticationFilter.class);
        }

        @Bean
        UserDetailsServiceImpl userDetailsService() {
            return Mockito.mock(UserDetailsServiceImpl.class);
        }
    }
}
