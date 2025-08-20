package com.thomasscott.catalogue.core.dtos.response;

import com.thomasscott.catalogue.core.entities.UserStatusAuditLogs;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserStatusAuditLogsDTO {
    private Long id;
    private String folderId;
    private String folderName;
    private UserStatusAuditLogs.FolderAuditStatus oldStatus;
    private UserStatusAuditLogs.FolderAuditStatus newStatus;
    private Instant changedAt;
    private UserDTO assignedTo;
    private UserDTO assignedBy;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserDTO {
        private String userId;
        private String name;
    }
} 