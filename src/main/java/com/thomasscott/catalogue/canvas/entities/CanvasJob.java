package com.thomasscott.catalogue.canvas.entities;

import com.thomasscott.catalogue.config.TenantAware;
import com.thomasscott.catalogue.core.entities.Folder;
import com.thomasscott.catalogue.core.entities.Image;
import com.thomasscott.catalogue.entity.TenantAwareEntity;

import lombok.*;
import jakarta.persistence.*;

import org.hibernate.annotations.Filter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;

@Entity
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "canvas_jobs")
@TenantAware
@Filter(name = "tenantFilter", condition = "tenant_id = :tenantId")
@EntityListeners(AuditingEntityListener.class)
public class CanvasJob extends TenantAwareEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String jobId;

    @ManyToOne
    @JoinColumn(name = "imageId", referencedColumnName = "imageId")
    private Image image;

    @ManyToOne
    @JoinColumn(name = "folderId", referencedColumnName = "folderId")
    private Folder folder;

    @Enumerated(EnumType.STRING)
    private Status status;

    @ManyToOne
    @JoinColumn(name = "themeId", referencedColumnName = "themeId")
    private Theme theme;

    @ManyToOne
    @JoinColumn(name = "location_id", referencedColumnName = "locationId")
    private Location location;

    @ManyToOne
    @JoinColumn(name = "fashion_model_id", referencedColumnName = "fashionModelId")
    private FashionModel fashionModel;

    @CreatedDate
    private Instant createdAt;

    @LastModifiedDate
    private Instant updatedAt;

    @Column(name = "execution_id")
    private String executionId;

    @Column(name = "task_id")
    private String taskId;


    public enum Status { ACCEPTED, ERROR, COMPLETE, SUCCESS }
}
