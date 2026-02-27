package com.avryahov.bankcardsapi.properties.auth;

public interface JwtProperties {

    String getSecret();

    long getExpiration();

    String getHeader();

    String getPrefix();
}
