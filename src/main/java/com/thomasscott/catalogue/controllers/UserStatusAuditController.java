package com.thomasscott.catalogue.controllers;

import com.thomasscott.catalogue.core.dtos.response.UserStatusAuditLogsDTO;
import com.thomasscott.catalogue.core.service.UserStatusAuditQueryService;
import com.thomasscott.catalogue.security.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/audit/user-status")
@RequiredArgsConstructor
@Slf4j
@Validated
public class UserStatusAuditController {

    private final UserStatusAuditQueryService auditQueryService;
    private final SecurityUtils securityUtils;

    @GetMapping("/folder/{folderId}")
    @Operation(
        summary = "Get audit history for a specific folder",
        description = "Retrieves the complete audit trail for a folder's status changes, ordered by most recent first"
    )
    @ApiResponse(
        responseCode = "200",
        description = "Successfully retrieved audit history",
        content = @Content(schema = @Schema(implementation = UserStatusAuditLogsDTO.class))
    )
    @PreAuthorize("hasRole('ADMIN') or hasRole('USER')")
    public ResponseEntity<List<UserStatusAuditLogsDTO>> getFolderAuditHistory(
            @Parameter(description = "The folder ID to get audit history for", required = true)
            @PathVariable String folderId) {
        
        log.info("Getting audit history for folder: {} by user: {}", folderId, securityUtils.getCurrentUserId());
        
        List<UserStatusAuditLogsDTO> auditHistory = auditQueryService.getAuditHistory(folderId);
        
        log.info("Retrieved {} audit records for folder: {}", auditHistory.size(), folderId);
        
        return ResponseEntity.ok(auditHistory);
    }

    @GetMapping("/user/{userId}")
    @Operation(
        summary = "Get audit history for a specific user",
        description = "Retrieves all audit logs where the specified user was assigned to folders, ordered by most recent first"
    )
    @ApiResponse(
        responseCode = "200",
        description = "Successfully retrieved user audit history",
        content = @Content(schema = @Schema(implementation = UserStatusAuditLogsDTO.class))
    )
    @PreAuthorize("hasRole('ADMIN') or #userId == authentication.name")
    public ResponseEntity<List<UserStatusAuditLogsDTO>> getUserAuditHistory(
            @Parameter(description = "The user ID to get audit history for", required = true)
            @PathVariable String userId) {
        
        log.info("Getting audit history for user: {} by user: {}", userId, securityUtils.getCurrentUserId());
        
        List<UserStatusAuditLogsDTO> auditHistory = auditQueryService.getAuditHistoryByUser(userId);
        
        log.info("Retrieved {} audit records for user: {}", auditHistory.size(), userId);
        
        return ResponseEntity.ok(auditHistory);
    }
} 