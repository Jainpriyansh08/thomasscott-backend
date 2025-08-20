package com.thomasscott.catalogue.core.service;

import com.thomasscott.catalogue.core.entities.Folder;
import com.thomasscott.catalogue.core.entities.UserStatusAuditLogs;

import java.util.List;

public interface UserStatusAuditService {
    
    /**
     * Record a status change for a folder
     * @param folder the folder whose status changed
     * @param oldStatus the previous status
     * @param newStatus the new status
     * @param assignedToUserId the user assigned to (can be null)
     * @param assignedByUserId the user who made the assignment (can be null)
     */
    void recordStatusChange(Folder folder, 
                           UserStatusAuditLogs.FolderAuditStatus oldStatus, 
                           UserStatusAuditLogs.FolderAuditStatus newStatus,
                           String assignedToUserId, 
                           String assignedByUserId);
    
    /**
     * Get audit history for a specific folder
     * @param folderId the folder ID
     * @return list of audit logs ordered by changed_at descending
     */
    List<UserStatusAuditLogs> getAuditHistory(String folderId);
    
    /**
     * Get audit history for a specific user
     * @param userId the user ID
     * @return list of audit logs ordered by changed_at descending
     */
    List<UserStatusAuditLogs> getAuditHistoryByUser(String userId);
} 