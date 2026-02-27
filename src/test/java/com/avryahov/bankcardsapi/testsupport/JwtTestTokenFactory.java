package com.avryahov.bankcardsapi.testsupport;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import java.nio.charset.StandardCharsets;
import java.util.Date;

public final class JwtTestTokenFactory {

    private JwtTestTokenFactory() {
    }

    public static String createBearerToken(String email, String role, String secret, long expirationMs) {
        long now = System.currentTimeMillis();
        String token = Jwts.builder()
                .setSubject(email)
                .setIssuedAt(new Date(now))
                .setExpiration(new Date(now + expirationMs))
                .claim("email", email)
                .claim("role", role)
                .signWith(SignatureAlgorithm.HS256, secret.getBytes(StandardCharsets.UTF_8))
                .compact();
        return "Bearer " + token;
    }
}
