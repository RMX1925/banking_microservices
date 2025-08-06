package com.banking.gateway.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.cors.reactive.CorsConfigurationSource;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class SecurityConfigTest {

    @Autowired
    private SecurityWebFilterChain securityWebFilterChain;

    @Autowired
    private ReactiveJwtDecoder jwtDecoder;

    @Autowired
    private CorsConfigurationSource corsConfigurationSource;

    @Test
    void securityWebFilterChain_shouldBeConfigured() {
        assertThat(securityWebFilterChain).isNotNull();
    }

    @Test
    void jwtDecoder_shouldBeConfigured() {
        assertThat(jwtDecoder).isNotNull();
    }

    @Test
    void corsConfigurationSource_shouldBeConfigured() {
        assertThat(corsConfigurationSource).isNotNull();
    }
}
