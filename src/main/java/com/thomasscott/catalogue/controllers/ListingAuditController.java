package com.thomasscott.catalogue.controllers;

import com.thomasscott.catalogue.marketplace.dtos.ListingAuditDTO;
import com.thomasscott.catalogue.marketplace.services.ListingAuditService;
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
@RequestMapping("/api/v1/audit/listings")
@RequiredArgsConstructor
@Slf4j
@Validated
public class ListingAuditController {

    private final ListingAuditService listingAuditService;
    private final SecurityUtils securityUtils;

    @GetMapping("/listing/{listingId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'LISTER')")
    @Operation(summary = "Get audit history for a specific listing", 
               description = "Retrieve audit history for a listing. Admins can view any listing, listers can only view their assigned listings.", 
               tags = {"Audit"})
    @ApiResponse(responseCode = "200", description = "Audit history retrieved successfully", 
                 content = @Content(schema = @Schema(implementation = ListingAuditDTO.class)))
    @ApiResponse(responseCode = "403", description = "Access denied")
    public ResponseEntity<List<ListingAuditDTO>> getListingAuditHistory(
            @Parameter(description = "The listing ID to get audit history for", required = true)
            @PathVariable String listingId) {
        
        log.info("Getting audit history for listing: {}", listingId);
        
        // TODO: Add authorization check to ensure listers can only view their assigned listings
        // For now, let the service handle the data retrieval
        
        List<ListingAuditDTO> auditHistory = listingAuditService.getAuditHistory(listingId);
        return ResponseEntity.ok(auditHistory);
    }

    @GetMapping("/user/{userId}")
    @PreAuthorize("hasRole('ADMIN') or #userId == authentication.name")
    @Operation(summary = "Get audit history for a specific user", 
               description = "Retrieve audit history for all listings assigned to a user. Admins can view any user, users can only view their own history.", 
               tags = {"Audit"})
    @ApiResponse(responseCode = "200", description = "User audit history retrieved successfully", 
                 content = @Content(schema = @Schema(implementation = ListingAuditDTO.class)))
    @ApiResponse(responseCode = "403", description = "Access denied")
    public ResponseEntity<List<ListingAuditDTO>> getUserListingAuditHistory(
            @Parameter(description = "The user ID to get audit history for", required = true)
            @PathVariable String userId) {
        
        log.info("Getting audit history for user: {}", userId);
        
        List<ListingAuditDTO> auditHistory = listingAuditService.getAuditHistoryByUser(userId);
        return ResponseEntity.ok(auditHistory);
    }
} 