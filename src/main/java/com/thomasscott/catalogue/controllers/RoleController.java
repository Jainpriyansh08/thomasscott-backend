package com.thomasscott.catalogue.controllers;

import com.thomasscott.catalogue.security.enums.RoleEnum;
import com.thomasscott.catalogue.security.dtos.response.RolesResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Set;
import java.util.stream.Collectors;

@Tag(name = "Role", description = "Endpoints for user roles")
@RestController
@RequestMapping("/api/v1/roles")
public class RoleController {

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    @Operation(
        summary = "Get current user's roles",
        description = "Returns the set of roles for the currently authenticated user.",
        tags = {"Role"},
        responses = {
            @ApiResponse(
                responseCode = "200",
                description = "Set of roles for the current user",
                content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = com.thomasscott.catalogue.security.dtos.response.RolesResponseDTO.class)
                )
            ),
            @ApiResponse(responseCode = "400", description = "Bad Request", content = @Content),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden", content = @Content),
            @ApiResponse(responseCode = "404", description = "Not Found", content = @Content),
            @ApiResponse(responseCode = "500", description = "Internal Server Error", content = @Content)
        }
    )
    public ResponseEntity<RolesResponseDTO> getMyRoles() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Set<RoleEnum> roles = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(auth -> !auth.contains(":"))
                .map(RoleEnum::valueOf)
                .collect(Collectors.toSet());
        return ResponseEntity.ok(new RolesResponseDTO(roles));
    }
} 