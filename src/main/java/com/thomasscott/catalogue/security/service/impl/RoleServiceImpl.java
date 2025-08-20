package com.thomasscott.catalogue.security.service.impl;

import com.thomasscott.catalogue.security.entities.Role;
import com.thomasscott.catalogue.security.enums.RoleEnum;
import com.thomasscott.catalogue.security.repository.RoleRepository;
import com.thomasscott.catalogue.security.service.RoleService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.Set;

@Service
@AllArgsConstructor
public class RoleServiceImpl implements RoleService {

    private final RoleRepository roleRepository;

    @Override
    public Set<Role> findRolesByNamesAndTenantId(Set<RoleEnum> roleNames, Long tenantId) {
    
        Set<Role> roles = roleRepository.findByNameInAndTenantId(roleNames, tenantId);
        
        if (roles.size() != roleNames.size()) {
            throw new RuntimeException("Some roles were not found for tenant ID: " + tenantId);
        }
        
        return roles;
    }
}
