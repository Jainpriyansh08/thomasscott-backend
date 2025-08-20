package com.thomasscott.catalogue.security.service;

import org.springframework.security.oauth2.jwt.Jwt;

import java.util.Set;

public interface JwtService {
    String generateToken(String email, Set<String> roles, Long tenantId, String userId);
    
    Jwt validateToken(String token);

    String getUserId(String token);

    Long getTenantId(String token);

}
