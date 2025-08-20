package com.thomasscott.catalogue.core.entities;

import com.thomasscott.catalogue.config.TenantAware;
import com.thomasscott.catalogue.entity.TenantAwareEntity;
import lombok.*;
import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

@Entity
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(
    name = "images",
    uniqueConstraints = {
        @UniqueConstraint(columnNames = {"s3_path"})
    }
)
@EntityListeners(AuditingEntityListener.class)
@TenantAware
public class Image extends TenantAwareEntity {
    @Id
    private String imageId;

    @Column(name = "folder_id")
    private String folderId;

    @NotNull
    @Column(name = "s3_path")
    private String s3Path;

    @Column(name = "ai_generated")
    private Boolean aiGenerated;

    @Column(name = "ai_generation_count")
    private Integer aiGenerationCount;

    @Column(name = "selected_for_listing", nullable = false)
    private Boolean selectedForListing;

    @Column(name = "canvas_job_image_id")
    private Long canvasJobImageId;

    @CreatedDate
    private Instant createdAt;

    @LastModifiedDate
    private Instant updatedAt;

    @PrePersist
    public void prePersist() {
        if (aiGenerated == null) {
            aiGenerated = false; // Default to false if not specified
        }
        if (aiGenerationCount == null) {
            aiGenerationCount = aiGenerated ? -1 : 0; // -1 for aiGenerated=true, 0 otherwise
        }
        if (selectedForListing == null) {
            selectedForListing = false;
        }
    }

    @PreUpdate
    public void preUpdate() {
        if (aiGenerated && aiGenerationCount != -1) {
            aiGenerationCount = -1; // Ensure aiGenerated=true images don't track
        }
    }
}