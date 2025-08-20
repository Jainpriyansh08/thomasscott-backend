package com.thomasscott.catalogue.security.entities;

import lombok.*;
import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.util.Set;
import java.util.HashSet;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "users")
@EntityListeners(AuditingEntityListener.class)
public class User {
    @Id
    private String userId;

    @ManyToOne
    @JoinColumn(name = "tenantId", referencedColumnName = "tenantId")
    private Tenant tenant;

    // we use FetchType.EAGER here because we want to load the roles when the user is loaded
    // The ON DELETE CASCADE ensures that when a role is deleted, 
    // its entries in the join table are automatically removed.
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "user_roles",
        joinColumns = @JoinColumn(name = "user_id"),
        inverseJoinColumns = @JoinColumn(name = "role_id", foreignKey = @ForeignKey(
            name = "fk_user_role_role",
            foreignKeyDefinition = "FOREIGN KEY (role_id) REFERENCES role(id) ON DELETE CASCADE"
        ))
    )
    @Builder.Default
    private Set<Role> roles = new HashSet<>();

    @Enumerated(EnumType.STRING)
    @Column(name = "invite_status")
    private InviteStatus inviteStatus;

    @CreatedDate
    private Instant createdAt;

    @LastModifiedDate
    private Instant updatedAt;

    private String name;
    private String email;
    
    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    public enum InviteStatus { PENDING, ACCEPTED }
}