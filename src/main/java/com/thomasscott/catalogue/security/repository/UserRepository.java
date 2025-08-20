package com.thomasscott.catalogue.security.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.thomasscott.catalogue.security.entities.User;

@Repository
public interface UserRepository extends JpaRepository<User, String> {
    Optional<User> findByEmail(String email);
    
    @Query("SELECT u FROM User u WHERE u.tenant.tenantId = :tenantId")
    List<User> findAllByTenantId(@Param("tenantId") Long tenantId);
    
    @Query("SELECT u FROM User u WHERE u.tenant.tenantId = :tenantId AND u.email = :email")
    Optional<User> findByTenantIdAndEmail(@Param("tenantId") Long tenantId, @Param("email") String email);
}
