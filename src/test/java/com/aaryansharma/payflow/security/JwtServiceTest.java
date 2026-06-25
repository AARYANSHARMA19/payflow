package com.aaryansharma.payflow.security;

import com.aaryansharma.payflow.config.JwtProperties;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class JwtServiceTest {

    private final JwtService jwtService = new JwtService(
            new JwtProperties("test-secret-key-for-payflow-unit-tests-0123456789-abcdefghij", 60));

    @Test
    void generatesAndValidatesToken() {
        String token = jwtService.generateToken("alice");

        assertThat(jwtService.isValid(token)).isTrue();
        assertThat(jwtService.extractSubject(token)).isEqualTo("alice");
    }

    @Test
    void rejectsTamperedToken() {
        String token = jwtService.generateToken("alice");

        assertThat(jwtService.isValid(token + "tampered")).isFalse();
    }

    @Test
    void rejectsGarbageToken() {
        assertThat(jwtService.isValid("not-a-jwt")).isFalse();
    }
}
