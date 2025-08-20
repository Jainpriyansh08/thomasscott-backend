package com.thomasscott.catalogue.security.repository;

import com.thomasscott.catalogue.security.entities.Role;
import com.thomasscott.catalogue.security.enums.RoleEnum;

import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleRepository extends JpaRepository<Role, Long> {
    Set<Role> findByNameInAndTenantId(Set<RoleEnum> names, Long tenantId);
}
