package com.avryahov.bankcardsapi.testsupport;

public final class TestConstants {

    public static final String FIRSTNAME = "Ivan";
    public static final String LASTNAME = "Ivanov";
    public static final String PASSWORD = "StrongPass1!";

    public static final String USER_EMAIL = "user@example.com";
    public static final String ADMIN_EMAIL = "admin@bank.local";
    public static final String SEEDED_USER_EMAIL = "ivan@bank.local";

    public static final String ADMIN_BEARER = "Bearer admin-token";
    public static final String USER_BEARER = "Bearer user-token";

    public static final String AUTH_HEADER = "Authorization";
    public static final String JSON_CONTENT_TYPE = "application/json";

    public static final long DEFAULT_EXPIRATION_SECONDS = 60L;

    private TestConstants() {
    }
}
