package com.thomasscott.catalogue.core.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.thomasscott.catalogue.security.entities.User;
import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "user_status_audit_logs")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class UserStatusAuditLogs {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "folder_id", nullable = false)
    private Folder folder;

    @Enumerated(EnumType.STRING)
    @Column(name = "old_status", length = 30)
    private FolderAuditStatus oldStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "new_status", length = 30, nullable = false)
    private FolderAuditStatus newStatus;

    @Column(name = "changed_at", nullable = false)
    private Instant changedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_to_user_id")
    private User assignedTo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_by_user_id")
    private User assignedBy;

    public enum FolderAuditStatus {
        NOT_ASSIGNED,
        ASSIGNED_FOR_GENERATION,
        AI_GENERATION_IN_PROGRESS,
        IMAGES_FINALIZED,
        QA_QC_IN_PROGRESS,
        READY_FOR_LISTING,
        LISTING_IN_PROGRESS,
        PRODUCT_LISTED
    }
} 