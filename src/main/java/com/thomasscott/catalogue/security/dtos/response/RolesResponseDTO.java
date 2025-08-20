package com.thomasscott.catalogue.security.dtos.response;

import com.thomasscott.catalogue.security.enums.RoleEnum;
import java.util.Set;

public record RolesResponseDTO(Set<RoleEnum> roles) {} 