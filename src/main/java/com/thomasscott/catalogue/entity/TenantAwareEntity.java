package com.thomasscott.catalogue.entity;

import com.thomasscott.catalogue.config.TenantContext;
import com.thomasscott.catalogue.security.JwtAuthenticationToken;
import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PrePersist;
import lombok.Data;

import org.hibernate.annotations.Filter;
import org.hibernate.annotations.FilterDef;
import org.hibernate.annotations.FilterJoinTable;
import org.hibernate.annotations.ParamDef;
import org.springframework.security.core.context.SecurityContextHolder;

@MappedSuperclass
@FilterDef(name = "tenantFilter",
        parameters = @ParamDef(name = "tenantId", type = Long.class))
@Filter(name = "tenantFilter", condition = "tenant_id = :tenantId")
@FilterJoinTable(name = "tenantFilter", condition = "tenant_id = :tenantId")
@Data
public abstract class TenantAwareEntity {
    @Column(name = "tenant_id", nullable = false, updatable = false)
    private Long tenantId;

    //To auto-set the tenant on new inserts:
    @PrePersist
    public void ensureTenant() {
        // only set if not already populated (e.g. on signup you set it manually)
        if (this.tenantId == null) {
            String tenantId = TenantContext.getCurrentTenant();
            this.tenantId = Long.parseLong(tenantId);
        }
    }
}

