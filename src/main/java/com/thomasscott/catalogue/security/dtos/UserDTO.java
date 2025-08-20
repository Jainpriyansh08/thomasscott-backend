package com.thomasscott.catalogue.security.dtos;

import lombok.Data;

import java.util.Set;

@Data
public class UserDTO {
    private String id;
    private String email;
    private Long tenantId;
    private Set<String> roles;

    private String password;
    private String name;
    private String tenantName;

    public String getTenantIdAsString() {
        return tenantId != null ? tenantId.toString() : null;
    }
}
