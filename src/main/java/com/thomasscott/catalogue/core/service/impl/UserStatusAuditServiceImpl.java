package com.thomasscott.catalogue.core.service.impl;

import com.thomasscott.catalogue.core.entities.Folder;
import com.thomasscott.catalogue.core.entities.UserStatusAuditLogs;
import com.thomasscott.catalogue.core.repositories.UserStatusAuditLogsRepository;
import com.thomasscott.catalogue.core.service.UserStatusAuditService;
import com.thomasscott.catalogue.security.entities.User;
import com.thomasscott.catalogue.security.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserStatusAuditServiceImpl implements UserStatusAuditService {

    private final UserStatusAuditLogsRepository auditRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public void recordStatusChange(Folder folder, 
                                 UserStatusAuditLogs.FolderAuditStatus oldStatus, 
                                 UserStatusAuditLogs.FolderAuditStatus newStatus,
                                 String assignedToUserId, 
                                 String assignedByUserId) {
        
        log.info("Recording folder status change audit log for folder {} from {} to {}", 
                folder.getFolderId(), oldStatus, newStatus);
        
        // Fetch users if provided
        User assignedToUser = null;
        User assignedByUser = null;
        
        if (assignedToUserId != null) {
            assignedToUser = userRepository.findById(assignedToUserId).orElse(null);
        }
        
        if (assignedByUserId != null) {
            assignedByUser = userRepository.findById(assignedByUserId).orElse(null);
        }
        
        UserStatusAuditLogs auditLog = UserStatusAuditLogs.builder()
                .folder(folder)
                .oldStatus(oldStatus)
                .newStatus(newStatus)
                .changedAt(Instant.now())
                .assignedTo(assignedToUser)
                .assignedBy(assignedByUser)
                .build();
        
        auditRepository.save(auditLog);
        
        log.info("Successfully recorded folder status change audit log for folder {}", folder.getFolderId());
    }

    @Override
    public List<UserStatusAuditLogs> getAuditHistory(String folderId) {
        return auditRepository.findByFolder_FolderIdOrderByChangedAtDesc(folderId);
    }

    @Override
    public List<UserStatusAuditLogs> getAuditHistoryByUser(String userId) {
        return auditRepository.findByAssignedTo_UserIdOrderByChangedAtDesc(userId);
    }
    
    /**
     * Maps Folder.EnhancementStatus to UserStatusAuditLogs.FolderAuditStatus
     */
    public static UserStatusAuditLogs.FolderAuditStatus mapEnhancementStatus(Folder.EnhancementStatus enhancementStatus) {
        if (enhancementStatus == null) {
            return null;
        }
        
        return switch (enhancementStatus) {
            case NOT_ASSIGNED -> UserStatusAuditLogs.FolderAuditStatus.NOT_ASSIGNED;
            case ASSIGNED_FOR_GENERATION -> UserStatusAuditLogs.FolderAuditStatus.ASSIGNED_FOR_GENERATION;
            case AI_GENERATION_IN_PROGRESS -> UserStatusAuditLogs.FolderAuditStatus.AI_GENERATION_IN_PROGRESS;
            case IMAGES_FINALIZED -> UserStatusAuditLogs.FolderAuditStatus.IMAGES_FINALIZED;
            case QA_QC_IN_PROGRESS -> UserStatusAuditLogs.FolderAuditStatus.QA_QC_IN_PROGRESS;
            case READY_FOR_LISTING -> UserStatusAuditLogs.FolderAuditStatus.READY_FOR_LISTING;
            case LISTING_IN_PROGRESS -> UserStatusAuditLogs.FolderAuditStatus.LISTING_IN_PROGRESS;
            case PRODUCT_LISTED -> UserStatusAuditLogs.FolderAuditStatus.PRODUCT_LISTED;
        };
    }
} 