package com.thomasscott.catalogue.core.service;

import com.thomasscott.catalogue.core.dtos.response.UserStatusAuditLogsDTO;

import java.util.List;

public interface UserStatusAuditQueryService {
    
    /**
     * Get audit history for a specific folder
     * @param folderId the folder ID
     * @return list of audit logs ordered by changed_at descending
     */
    List<UserStatusAuditLogsDTO> getAuditHistory(String folderId);
    
    /**
     * Get audit history for a specific user
     * @param userId the user ID
     * @return list of audit logs ordered by changed_at descending
     */
    List<UserStatusAuditLogsDTO> getAuditHistoryByUser(String userId);
} 