package com.thomasscott.catalogue.security.service.impl;

import com.thomasscott.catalogue.security.service.JwtService;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.Instant;
import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Value;
import java.util.ArrayList;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class JwtServiceImpl implements JwtService {

    private final JwtEncoder jwtEncoder;
    private final JwtDecoder jwtDecoder;

    @Value("${jwt.expiration-seconds:3600}") // Default to 1 hour
    private long expirationSeconds;

    @Override
    public String generateToken(String email, Set<String> roles, Long tenantId, String userId) {
        Instant now = Instant.now();
        Instant expiry = now.plus(1, ChronoUnit.HOURS);
        
        JwsHeader jwsHeader = JwsHeader.with(MacAlgorithm.HS256).build();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("catalogue-app")
                .issuedAt(now)
            .expiresAt(expiry)
                .subject(email)
            .claim("roles", roles)
            .claim("tenantId", tenantId.toString())
                .claim("userId", userId)
                .build();

        return jwtEncoder.encode(JwtEncoderParameters.from(jwsHeader, claims)).getTokenValue();
    }

    public Jwt validateToken(String token) {
        try {
            return jwtDecoder.decode(token); // Returns Jwt object if valid
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid JWT token: " + e.getMessage(), e);
        }
    }

    @Override
    public String getUserId(String token) {
        Jwt jwt = validateToken(token);
        return jwt.getClaim("userId");
    }

    @Override
    public Long getTenantId(String token) {
        Jwt jwt = validateToken(token);
        String tenantIdStr = jwt.getClaim("tenantId");
        return Long.parseLong(tenantIdStr);
    }

    public List<String> getRoles(String token) {
        Jwt jwt = jwtDecoder.decode(token);
        return jwt.getClaim("roles");
    }   

    public Jwt getJwt(String token) {
        return jwtDecoder.decode(token);
    }
}