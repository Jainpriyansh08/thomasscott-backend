package com.thomasscott.catalogue.security.service;

import com.thomasscott.catalogue.security.entities.Role;
import com.thomasscott.catalogue.security.enums.RoleEnum;

import java.util.Set;

public interface RoleService {
    Set<Role> findRolesByNamesAndTenantId(Set<RoleEnum> names, Long tenantId);
}
