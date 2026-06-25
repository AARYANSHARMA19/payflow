package com.aaryansharma.payflow.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuration for JWT signing, bound from the {@code app.jwt} prefix.
 */
@ConfigurationProperties(prefix = "app.jwt")
public record JwtProperties(String secret, long expirationMinutes) {
}
