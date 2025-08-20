package com.thomasscott.catalogue.config;

import jakarta.persistence.EntityManager;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.hibernate.Session;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Aspect
@Component
@Slf4j
public class TenantFilterAspect {
    
    private final EntityManager entityManager;

    public TenantFilterAspect(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Around("execution(* com.thomasscott.catalogue.core.repositories.TenantAwareRepository+.*(..))")
    @Transactional(propagation = Propagation.REQUIRED)
    public Object enableTenantFilter(ProceedingJoinPoint joinPoint) throws Throwable {
        String methodName = joinPoint.getSignature().getName();
        String className = joinPoint.getTarget().getClass().getName();
        log.debug("Intercepting method: {} in class: {}", methodName, className);
        
        Long tenantId = TenantContext.getCurrentTenantAsLong();
        if (tenantId == null) {
            log.warn("No tenant ID found in context for method: {} in class: {}", methodName, className);
            return joinPoint.proceed();
        }

        Session session = null;
        try {
            session = entityManager.unwrap(Session.class);
            var filter = session.enableFilter("tenantFilter");
            filter.setParameter("tenantId", tenantId);
            log.debug("Enabled tenant filter with tenantId: {} for method: {} in class: {}", 
                tenantId, methodName, className);
            
            return joinPoint.proceed();
        } catch (Exception e) {
            log.error("Failed to enable tenant filter: {}", e.getMessage(), e);
            throw e;
        } finally {
            if (session != null) {
                try {
                    session.disableFilter("tenantFilter");
                    log.debug("Disabled tenant filter for method: {} in class: {}", methodName, className);
                } catch (Exception e) {
                    log.error("Failed to disable tenant filter: {}", e.getMessage(), e);
                }
            }
        }
    }
} 