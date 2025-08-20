package com.thomasscott.catalogue.security.service.impl;

import com.thomasscott.catalogue.security.entities.Tenant;
import com.thomasscott.catalogue.security.repository.TenantRepository;
import com.thomasscott.catalogue.security.service.TenantService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TenantServiceImpl implements TenantService {
    
    private final TenantRepository tenantRepository;

    @Override
    public Tenant findTenantById(Long tenantId) {
        return tenantRepository.findById(tenantId)
            .orElseThrow(() -> new RuntimeException("Tenant not found"));
    }
} 