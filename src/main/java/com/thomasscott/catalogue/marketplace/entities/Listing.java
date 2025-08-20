package com.thomasscott.catalogue.marketplace.entities;

import com.thomasscott.catalogue.config.TenantAware;
import com.thomasscott.catalogue.core.entities.Folder;
import com.thomasscott.catalogue.entity.TenantAwareEntity;
import com.thomasscott.catalogue.security.entities.User;

import lombok.*;
import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import org.hibernate.annotations.GenericGenerator;

import java.time.Instant;

@Entity
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "listings")
@EntityListeners(AuditingEntityListener.class)
@TenantAware
public class Listing extends TenantAwareEntity {
    @Id
    @GeneratedValue(generator = "uuid2")
    @GenericGenerator(name = "uuid2", strategy = "uuid2")
    private String listingId;

    @ManyToOne
    @JoinColumn(name = "folderId", referencedColumnName = "folderId")
    private Folder folder;

    @ManyToOne
    @JoinColumn(name = "marketplaceId", referencedColumnName = "marketplaceId")
    private Marketplace marketplace;

    @ManyToOne
    @JoinColumn(name = "assignedTo", referencedColumnName = "userId")
    private User assignedTo;

    @Enumerated(EnumType.STRING)
    private Status status;

    @CreatedDate
    private Instant createdAt;

    @LastModifiedDate
    private Instant updatedAt;

    private String listingLink;

    public enum Status { NA, IN_PROGRESS, COMPLETED }
}
