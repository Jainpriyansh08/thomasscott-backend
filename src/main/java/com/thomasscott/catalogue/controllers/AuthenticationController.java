package com.thomasscott.catalogue.controllers;

import com.thomasscott.catalogue.security.dtos.UserDTO;
import com.thomasscott.catalogue.security.dtos.request.LoginRequest;
import com.thomasscott.catalogue.security.dtos.request.SignUpRequest;
import com.thomasscott.catalogue.security.dtos.response.AuthResponse;
import com.thomasscott.catalogue.security.service.UserService;
import com.thomasscott.catalogue.security.service.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Validated
@Slf4j
public class AuthenticationController {

    private final UserService userService;
    private final JwtService jwtService;

    @PostMapping("/signup")
    @Operation(summary = "User signup", description = "Register a new user", tags = {"Authentication"})
    public ResponseEntity<AuthResponse> signup(
            @Parameter(description = "Signup request body", required = true) @RequestBody @Valid SignUpRequest request) {
        log.info("Received signup request: {}", request);
        UserDTO userDTO = userService.signup(request);
        String token = jwtService.generateToken(userDTO.getEmail(), userDTO.getRoles(), userDTO.getTenantId(), userDTO.getId());
        return ResponseEntity.ok(new AuthResponse(token));
    }

    @PostMapping("/login")
    @Operation(summary = "User login", description = "Authenticate a user", tags = {"Authentication"})
    public ResponseEntity<AuthResponse> login(
            @Parameter(description = "Login request body", required = true) @RequestBody @Valid LoginRequest request) {
        UserDTO userDTO = userService.login(request);
        String token = jwtService.generateToken(userDTO.getEmail(), userDTO.getRoles(), userDTO.getTenantId(), userDTO.getId());
        return ResponseEntity.ok(new AuthResponse(token));
    }
}