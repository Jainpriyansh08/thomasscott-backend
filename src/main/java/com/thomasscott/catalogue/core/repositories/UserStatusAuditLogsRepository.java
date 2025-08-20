package com.thomasscott.catalogue.core.repositories;

import com.thomasscott.catalogue.core.entities.UserStatusAuditLogs;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserStatusAuditLogsRepository extends JpaRepository<UserStatusAuditLogs, Long> {
    
    /**
     * Find all audit logs for a specific folder, ordered by changed_at descending
     */
    List<UserStatusAuditLogs> findByFolder_FolderIdOrderByChangedAtDesc(String folderId);
    
    /**
     * Find all audit logs for a specific user (assigned_to), ordered by changed_at descending
     */
    List<UserStatusAuditLogs> findByAssignedTo_UserIdOrderByChangedAtDesc(String userId);
    
    /**
     * Find all audit logs for a specific user (assigned_by), ordered by changed_at descending
     */
    List<UserStatusAuditLogs> findByAssignedBy_UserIdOrderByChangedAtDesc(String userId);
} 