package com.avryahov.bankcardsapi.properties.auth;

import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Setter
@Component
@ConfigurationProperties(prefix = "app.jwt")
public class JwtConfigurationProperties implements JwtProperties {

    private String secret;
    private long expiration;
    private String header;
    private String prefix;

    @Override
    public String getSecret() {
        return secret;
    }

    @Override
    public long getExpiration() {
        return expiration;
    }

    @Override
    public String getHeader() {
        return header;
    }

    @Override
    public String getPrefix() {
        return prefix;
    }

}
