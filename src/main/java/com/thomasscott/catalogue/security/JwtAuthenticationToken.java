package com.thomasscott.catalogue.security;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;

import java.util.Collection;

@EqualsAndHashCode(callSuper = true)
@Getter
@Setter
public class JwtAuthenticationToken extends AbstractAuthenticationToken {
        private final String username;
        private final String tenantId;
        private final Object credentials;
        private final String userId;

    public JwtAuthenticationToken(String username, String tenantId, Collection<? extends GrantedAuthority> authorities, String userId) {
        super(authorities);
        this.username = username;
        this.tenantId = tenantId;
        this.credentials = null;
        this.userId = userId;
        setAuthenticated(true); // Token is pre-authenticated
    }

    @Override
    public Object getPrincipal() {
        return username;
    }

    public String getTenantId() {
        return tenantId;
    }

    public Long getTenantIdAsLong() {
        return Long.parseLong(tenantId);
    }
}
