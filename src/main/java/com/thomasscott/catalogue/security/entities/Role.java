package com.thomasscott.catalogue.security.entities;

import com.thomasscott.catalogue.config.TenantAware;
import com.thomasscott.catalogue.entity.TenantAwareEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import com.thomasscott.catalogue.security.enums.RoleEnum;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "role", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"name", "tenant_id"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
@TenantAware
public class Role extends TenantAwareEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @Size(min = 2, max = 50)
    @Convert(converter = RoleEnumConverter.class)
    @Column(length = 50, nullable = false)
    private RoleEnum name;

    @Column(name = "description")
    private String description;

    // we use FetchType.EAGER here because we want to load the permissions when the role is loaded
    // The ON DELETE CASCADE ensures that when a permission is deleted, 
    // its entries in the join table are automatically removed.
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "role_permissions",
        joinColumns = @JoinColumn(name = "role_id"),
        inverseJoinColumns = @JoinColumn(name = "permission_id", foreignKey = @ForeignKey(
            name = "fk_role_permission_permission",
            foreignKeyDefinition = "FOREIGN KEY (permission_id) REFERENCES permission(id) ON DELETE CASCADE"
        ))
    )
    private Set<Permission> permissions = new HashSet<>();
    
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private Instant updatedAt;
}