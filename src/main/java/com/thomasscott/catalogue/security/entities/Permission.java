package com.thomasscott.catalogue.security.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.AssertTrue;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;

@Entity
@Table(name = "permission", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"resource_id", "action_id"})
})
@Data
@NoArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class Permission {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "resource_id", nullable = false, foreignKey = @ForeignKey(
        name = "fk_permission_resource",
        foreignKeyDefinition = "FOREIGN KEY (resource_id) REFERENCES resource(id) ON DELETE CASCADE"
    ))
    private Resource resource;

    @ManyToOne
    @JoinColumn(name = "action_id", nullable = false, foreignKey = @ForeignKey(
        name = "fk_permission_action",
        foreignKeyDefinition = "FOREIGN KEY (action_id) REFERENCES action(id) ON DELETE CASCADE"
    ))
    private Action action;

    @Column(name = "permission_name", nullable = false, unique = true)
    private String permissionName;
    
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private Instant updatedAt;

    @AssertTrue(message = "Permission name must follow format 'resource:action'")
    private boolean isPermissionNameValid() {
        if (permissionName == null) return false;
        return permissionName.matches("[a-zA-Z0-9_-]+:[a-zA-Z0-9_-]+");
    }


    // Convenience method to get permission as resource:action string
    public String asString() {
        return resource != null && action != null ? 
               resource.getName() + ":" + action.getName() : null;
    }
    
}