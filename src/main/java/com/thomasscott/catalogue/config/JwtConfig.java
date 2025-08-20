package com.thomasscott.catalogue.config;

import com.nimbusds.jose.util.Base64;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;

import javax.crypto.spec.SecretKeySpec;

@Configuration
public class JwtConfig {

    private static final String HMAC_SHA256 = "HmacSHA256";
    private static final int MIN_KEY_LENGTH_BYTES = 32; // 256 bits

    @Value("${jwt.secret}")
    private String secret;

    @Bean
    @Primary
    public JwtEncoder jwtEncoder() {
        SecretKeySpec keySpec = createSecretKeySpec();
        return new NimbusJwtEncoder(new ImmutableSecret<>(keySpec));
    }

    @Bean
    public JwtDecoder jwtDecoder() {
        SecretKeySpec keySpec = createSecretKeySpec();
        return NimbusJwtDecoder.withSecretKey(keySpec).build();
    }

    private SecretKeySpec createSecretKeySpec() {
        byte[] keyBytes = Base64.from(secret).decode();
        if (secret.isEmpty()) {
            throw new IllegalArgumentException("JWT secret key must be configured.");
        }
        if (keyBytes.length < MIN_KEY_LENGTH_BYTES) {
            throw new IllegalArgumentException(
                "JWT secret must be at least " + MIN_KEY_LENGTH_BYTES + " bytes for " + HMAC_SHA256 + 
                ", got " + keyBytes.length + " bytes"
            );
        }
        return new SecretKeySpec(keyBytes, HMAC_SHA256);
    }

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter converter = new JwtGrantedAuthoritiesConverter();
        converter.setAuthoritiesClaimName("roles"); // Map 'roles' claim to authorities
        converter.setAuthorityPrefix(""); // Remove default 'ROLE_' prefix

        JwtAuthenticationConverter authConverter = new JwtAuthenticationConverter();
        authConverter.setJwtGrantedAuthoritiesConverter(converter);
        return authConverter;
    }
}