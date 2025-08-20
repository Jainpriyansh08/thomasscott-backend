package com.thomasscott.catalogue.security.dtos.response;

import com.thomasscott.catalogue.security.enums.RoleEnum;

public record UserResponseDTO(String userId, String name, RoleEnum role) {} 