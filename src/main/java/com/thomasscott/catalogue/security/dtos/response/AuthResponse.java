package com.thomasscott.catalogue.security.dtos.response;

import lombok.Data;

@Data
public class AuthResponse {
    private String jwtToken;

    public AuthResponse(String token) {
        this.jwtToken = token;
    }
}