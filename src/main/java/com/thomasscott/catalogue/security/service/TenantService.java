package com.thomasscott.catalogue.security.service;

import com.thomasscott.catalogue.security.entities.Tenant;

public interface TenantService {
    Tenant findTenantById(Long tenantId);
} 