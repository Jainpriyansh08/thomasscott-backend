package com.thomasscott.catalogue.controllers;

import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.format.annotation.DateTimeFormat;
import com.thomasscott.catalogue.core.dtos.request.FolderAssignmentRequest;
import com.thomasscott.catalogue.core.dtos.request.FolderEnhancementRequest;
import com.thomasscott.catalogue.core.dtos.request.FolderFilterDTO;
import com.thomasscott.catalogue.core.dtos.request.FolderIdsRequest;
import com.thomasscott.catalogue.core.dtos.response.PaginatedFolderResponse;
import com.thomasscott.catalogue.core.dtos.response.PaginatedFolderWithImagesResponse;
import com.thomasscott.catalogue.core.service.FolderService;
import com.thomasscott.catalogue.core.service.ImageFolderService;
import com.thomasscott.catalogue.security.SecurityUtils;
import com.thomasscott.catalogue.core.entities.Folder;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/api/v1/folders")
@RequiredArgsConstructor
@Slf4j
@Validated
public class FolderController {

    private final FolderService folderService;
    private final ImageFolderService imageFolderService;
    private final SecurityUtils securityUtils;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'CREATOR')")
    @Operation(summary = "Get all folders", description = "Retrieve a list of all folders with optional filtering/search", tags = {"Folder"})
    public ResponseEntity<PaginatedFolderResponse> getFolders(
            @Parameter(description = "Pagination information", required = true) Pageable pageable,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Folder.EnhancementStatus status,
            @RequestParam(required = false) List<String> assignedTo,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) java.time.Instant startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) java.time.Instant endDate,
            @RequestParam(required = false) List<String> folderIds) {
        FolderFilterDTO filter = new FolderFilterDTO(name, status, assignedTo, startDate, endDate, folderIds);
        PaginatedFolderResponse paginatedFolderResponse;
        if (securityUtils.isAdmin()) {
            paginatedFolderResponse = folderService.getFolders(filter, pageable);
        } else {
            String userId = securityUtils.getCurrentUserId();
            filter.setAssignedTo(Collections.singletonList(userId)); // force filter by current user
            paginatedFolderResponse = folderService.getFolders(filter, pageable);
        }
        return ResponseEntity.ok(paginatedFolderResponse);
    }

    /**
     * Get folders list with image s3 paths
     * 
     * @param pageable
     * @return
     */
    @GetMapping("/images")
    @PreAuthorize("hasAnyRole('ADMIN', 'CREATOR')")
    @Operation(summary = "Get folders with images", description = "Retrieve folders with image paths and optional filtering/search. Pass folderIds as a JSON array in the request body.", tags = {"Folder"})
    public ResponseEntity<PaginatedFolderWithImagesResponse> getFoldersWithImages(
            @Parameter(description = "Pagination information", required = true) Pageable pageable,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Folder.EnhancementStatus status,
            @RequestParam(required = false) List<String> assignedTo,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) java.time.Instant startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) java.time.Instant endDate,
            @RequestBody(required = false) FolderIdsRequest folderIdsRequest) {
        java.util.List<String> folderIds = folderIdsRequest != null ? folderIdsRequest.getFolderIds() : null;
        FolderFilterDTO filter = new FolderFilterDTO(name, status, assignedTo, startDate, endDate, folderIds);
        PaginatedFolderWithImagesResponse response = imageFolderService.getFoldersWithImages(filter, pageable);
        return ResponseEntity.ok(response);
    }

    /**
     * Assign folders to a user
     * @param request - FolderAssignmentRequest
     * @return - ResponseEntity<Void>
     */
    @PutMapping(value = "/assign", consumes = "application/json")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Assign folder to a user", description = "Assign the given folder/folders to a user", tags = {"Folder"})
    public ResponseEntity<Void> assignFolders(@RequestBody @Valid FolderAssignmentRequest request) {
        log.info("Received request: {}", request);

        folderService.assignFoldersToUser(request.getFolderIds(), request.getUserId());

        return ResponseEntity.noContent().build(); // Return 204 No Content
    }

    /**
     * change enhancement status of a folder
     * @param request - FolderEnhancementRequest
     * @return - ResponseEntity<Void>
     */
    @PutMapping(value = "/status", consumes = "application/json")
    @PreAuthorize("hasAnyRole('ADMIN', 'CREATOR')")
    @Operation(
        summary = "Change folder enhancement status",
        description = "Update the enhancement status of a specified folder. Some status transitions may be restricted (e.g., cannot change from COMPLETED to IN_PROGRESS). Requires ADMIN role.",
        tags = {"Folder"}
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "204",
            description = "Enhancement status successfully updated"
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Invalid request parameters or invalid status transition",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(
                    example = """
                    {
                        "error": "Invalid request parameters",
                        "message": "Cannot change enhancement status from COMPLETED to IN_PROGRESS"
                    }
                    """
                )
            )
        ),
        @ApiResponse(
            responseCode = "403",
            description = "Forbidden",
                content = @Content(
                mediaType = "application/json",
                schema = @Schema(
                        example = """
                    {
                        "error": "Access Denied",
                        "message": "You do not have permission to perform this action."
                    }
                    """
                )
            )
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Folder not found",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(
                    example = """
                    {
                        "error": "Not Found",
                        "message": "Folder with folderId abc not found"
                    }
                    """
                )
            )
        )
    })
    public ResponseEntity<Void> changeEnhancementStatus(
        @RequestBody @Valid FolderEnhancementRequest request) {
        log.info("Received request: {}", request);
        folderService.changeEnhancementStatus(request.folderId(), request.enhancementStatus());
        log.info("Successfully changed enhancement status");
        return ResponseEntity.noContent().build();
    }

}
