package com.thomasscott.catalogue.core.service.impl;

import com.thomasscott.catalogue.core.dtos.response.UserStatusAuditLogsDTO;
import com.thomasscott.catalogue.core.entities.UserStatusAuditLogs;
import com.thomasscott.catalogue.core.service.UserStatusAuditQueryService;
import com.thomasscott.catalogue.core.service.UserStatusAuditService;
import com.thomasscott.catalogue.security.entities.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserStatusAuditQueryServiceImpl implements UserStatusAuditQueryService {

    private final UserStatusAuditService auditService;

    @Override
    @Transactional(readOnly = true)
    public List<UserStatusAuditLogsDTO> getAuditHistory(String folderId) {
        List<UserStatusAuditLogs> auditLogs = auditService.getAuditHistory(folderId);
        return auditLogs.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserStatusAuditLogsDTO> getAuditHistoryByUser(String userId) {
        List<UserStatusAuditLogs> auditLogs = auditService.getAuditHistoryByUser(userId);
        return auditLogs.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    private UserStatusAuditLogsDTO convertToDTO(UserStatusAuditLogs auditLog) {
        UserStatusAuditLogsDTO dto = new UserStatusAuditLogsDTO();
        dto.setId(auditLog.getId());
        dto.setFolderId(auditLog.getFolder().getFolderId());
        dto.setFolderName(auditLog.getFolder().getName());
        dto.setOldStatus(auditLog.getOldStatus());
        dto.setNewStatus(auditLog.getNewStatus());
        dto.setChangedAt(auditLog.getChangedAt());

        // Convert assigned to user
        if (auditLog.getAssignedTo() != null) {
            User assignedTo = auditLog.getAssignedTo();
            dto.setAssignedTo(new UserStatusAuditLogsDTO.UserDTO(
                    assignedTo.getUserId(),
                    assignedTo.getName()
            ));
        }

        // Convert assigned by user
        if (auditLog.getAssignedBy() != null) {
            User assignedBy = auditLog.getAssignedBy();
            dto.setAssignedBy(new UserStatusAuditLogsDTO.UserDTO(
                    assignedBy.getUserId(),
                    assignedBy.getName()
            ));
        }

        return dto;
    }
} 