package com.avryahov.bankcardsapi.config;

import com.avryahov.bankcardsapi.domain.dto.wrapper.ErrorResponse;
import com.avryahov.bankcardsapi.exception.base.ExceptionDomainZone;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;

@Configuration
public class JwtConfig {

    @Bean
    public AuthenticationEntryPoint jwtAuthenticationEntryPoint(ObjectMapper objectMapper) {
        return (request, response, ex) -> writeError(
                objectMapper,
                response,
                HttpStatus.UNAUTHORIZED,
                "Authentication is required",
                ExceptionDomainZone.AUTH.format(1001),
                request.getRequestURI()
        );
    }

    @Bean
    public AccessDeniedHandler jwtAccessDeniedHandler(ObjectMapper objectMapper) {
        return (request, response, ex) -> writeError(
                objectMapper,
                response,
                HttpStatus.FORBIDDEN,
                "Access denied",
                ExceptionDomainZone.AUTH.format(1003),
                request.getRequestURI()
        );
    }

    private void writeError(
            ObjectMapper objectMapper,
            HttpServletResponse response,
            HttpStatus status,
            String message,
            String code,
            String path
    ) throws IOException {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        ErrorResponse errorResponse = ErrorResponse.of(
                status.value(),
                message,
                code,
                Map.of("reason", status.getReasonPhrase()),
                path
        );
        objectMapper.writeValue(response.getWriter(), errorResponse);
    }
}
