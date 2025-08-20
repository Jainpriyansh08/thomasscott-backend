package com.thomasscott.catalogue.security.repository;


import com.thomasscott.catalogue.security.entities.Tenant;
import org.springframework.data.jpa.repository.JpaRepository;


public interface TenantRepository extends JpaRepository<Tenant, Long> { }
