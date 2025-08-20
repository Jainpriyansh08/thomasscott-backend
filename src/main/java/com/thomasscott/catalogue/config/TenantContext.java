package com.thomasscott.catalogue.config;

import com.thomasscott.catalogue.security.JwtAuthenticationToken;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

@Slf4j
public class TenantContext {

    private static final ThreadLocal<String> fallbackTenant = new ThreadLocal<>();

    public static void setCurrentTenant(String tenant) {
        fallbackTenant.set(tenant);
        log.debug("Manually setting tenant context to '{}'", tenant);
    }

    public static String getCurrentTenant() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth instanceof JwtAuthenticationToken jwtAuth) {
            return jwtAuth.getTenantId();
        }

        // Fallback if no JWT auth present (e.g., unauthenticated callbacks)
        return fallbackTenant.get();
    }

    public static Long getCurrentTenantAsLong() {
        String tenant = getCurrentTenant();
        return tenant != null ? Long.parseLong(tenant) : null;
    }

    public static void clear() {
        fallbackTenant.remove();
    }
}
