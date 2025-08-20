package com.thomasscott.catalogue.filters;

import com.thomasscott.catalogue.security.JwtAuthenticationToken;
import com.thomasscott.catalogue.security.service.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.lang.NonNull;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@Component
@AllArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
        String path = request.getRequestURI();
        return path.equals("/catalogue/auth/signup") || path.equals("/catalogue/auth/login")
                || path.equals("/catalogue/api/v1/canvas-job/callback") || path.equals("/catalogue/canvas-job/callback")
        || path.equals("/catalogue/v3/api-docs") || path.equals("/catalogue/swagger-ui") || path.equals("/catalogue/swagger-ui/index.html");
    }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request, 
                                  @NonNull HttpServletResponse response, 
                                  @NonNull FilterChain chain)
            throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {   
            String token = header.substring(7);
            try {
                Jwt jwt = jwtService.validateToken(token);
                String username = jwt.getSubject();
                String tenantId = jwt.getClaim("tenantId");
                String userId = jwt.getClaim("userId");
                List<String> roles = jwt.getClaim("roles"); // this is a comma separated list of roles
                List<SimpleGrantedAuthority> authorities = roles.stream()
                        .map(SimpleGrantedAuthority::new)
                        .collect(Collectors.toList());
                JwtAuthenticationToken auth = new JwtAuthenticationToken(username, tenantId, authorities, userId);
                SecurityContextHolder.getContext().setAuthentication(auth); // Store tenant_id in SecurityContext
            } catch (IllegalArgumentException e) {
                SecurityContextHolder.clearContext();
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid or expired token: " + e.getMessage());
                return;
            }
        }
        chain.doFilter(request, response);
    }

}