package com.thomasscott.catalogue.core.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.thomasscott.catalogue.config.TenantAware;
import com.thomasscott.catalogue.entity.TenantAwareEntity;
import lombok.*;
import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import org.hibernate.annotations.Filter;

import java.time.Instant;

@Entity
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "folders")
@EntityListeners(AuditingEntityListener.class)
@TenantAware
@Filter(name = "tenantFilter", condition = "tenant_id = :tenantId")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Folder extends TenantAwareEntity {
    @Id
    private String folderId;

    @Column(name = "upload_session_id")
    private String uploadSessionId;

    @Column(name = "assigned_to")
    private String assignedTo;

    @Column(name = "assigned_by")
    private String assignedBy;

    @Column(name = "name", nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "enhancement_status")
    private EnhancementStatus enhancementStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "listing_status")
    private ListingStatus listingStatus;

    @Column(name = "image_count", nullable = false)
    private int imageCount;

    @CreatedDate
    private Instant createdAt;

    @LastModifiedDate
    private Instant updatedAt;

    public enum EnhancementStatus { NOT_ASSIGNED, ASSIGNED_FOR_GENERATION, AI_GENERATION_IN_PROGRESS, IMAGES_FINALIZED, QA_QC_IN_PROGRESS, READY_FOR_LISTING, LISTING_IN_PROGRESS, PRODUCT_LISTED }
    public enum ListingStatus { NA, IN_PROGRESS, COMPLETED }
}