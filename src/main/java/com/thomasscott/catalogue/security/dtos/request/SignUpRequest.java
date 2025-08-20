package com.thomasscott.catalogue.security.dtos.request;

import com.thomasscott.catalogue.security.enums.RoleEnum;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.util.Set;

@Data
@EqualsAndHashCode(callSuper=true)
public class SignUpRequest extends LoginRequest {
    @NotEmpty(message = "Roles are required")
    private Set<RoleEnum> roles;
    @NotNull(message = "Tenant ID is required")
    private Long tenantId;
    @NotBlank(message = "Name is required")
    private String name;

    public String getTenantIdAsString() {
        return tenantId != null ? tenantId.toString() : null;
    }
}