package com.thomasscott.catalogue.controllers;

import com.thomasscott.catalogue.marketplace.dtos.ListingWithDetailsProjection;
import com.thomasscott.catalogue.marketplace.dtos.PaginatedListingResponse;
import com.thomasscott.catalogue.marketplace.services.ListingService;
import com.thomasscott.catalogue.marketplace.dtos.ListingStatusChangeRequest;
import com.thomasscott.catalogue.marketplace.dtos.ListingFilterDTO;
import com.thomasscott.catalogue.marketplace.entities.Listing;
import com.thomasscott.catalogue.marketplace.dtos.ListingAssignmentRequest;
import com.thomasscott.catalogue.marketplace.dtos.BulkListingUpdateResponse;
import com.thomasscott.catalogue.marketplace.services.BulkListingUpdateService;
import com.thomasscott.catalogue.security.SecurityUtils;
import com.thomasscott.catalogue.core.service.ListingImageDownloadService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.core.io.Resource;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;

@RestController
@RequestMapping("/api/v1/listings")
@RequiredArgsConstructor
public class ListingController {
    private final ListingService listingService;
    private final SecurityUtils securityUtils;
    private final ListingImageDownloadService listingImageDownloadService;
    private final BulkListingUpdateService bulkListingUpdateService;

    /**
     * Get all listings. Works for both admins and listers.
     * For admins, it returns all listings.
     * For listers, it returns only the listings assigned to them.
     * @return
     */
   @GetMapping
   @PreAuthorize("hasAnyRole('ADMIN', 'LISTER')")
   @Operation(summary = "Get all listings", description = "Get all listings with optional filters: startDate, endDate, assignedTo, status", tags = {"Listings"})
   @ApiResponse(responseCode = "200", description = "Listings retrieved successfully", content = @Content(schema = @Schema(implementation = ListingWithDetailsProjection.class)))
   @ApiResponse(responseCode = "403", description = "Forbidded")
   public ResponseEntity<PaginatedListingResponse> getAllListings(
           Pageable pageable,
           @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) java.time.Instant startDate,
           @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) java.time.Instant endDate,
           @RequestParam(required = false) String assignedTo,
           @RequestParam(required = false) Listing.Status status
   ) {
       ListingFilterDTO filter = new ListingFilterDTO();
       filter.setStartDate(startDate);
       filter.setAssignedTo(assignedTo);
       filter.setEndDate(endDate);
       filter.setStatus(status);

       // If LISTER, force assignedTo to current user.  
       if (!securityUtils.isAdmin()) {
        filter.setAssignedTo(securityUtils.getCurrentUserId());
       }
     
       return ResponseEntity.ok(listingService.getAllListings(filter, pageable));
   }

    /**
     * Change the status of a listing
     * @param request ListingStatusChangeRequest
     * @return 204 No Content
     */
    @PatchMapping("/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'LISTER')")
    @Operation(summary = "Change listing status", description = "Change the status of a listing. Allowed roles: ADMIN, LISTER", tags = {"Listings"})
    @ApiResponse(responseCode = "204", description = "Listing status updated successfully")
    @ApiResponse(responseCode = "404", description = "Listing not found", content = @Content(schema = @Schema(example = "{ 'error': 'Not Found', 'message': 'Listing not found' }")))
    @ApiResponse(responseCode = "400", description = "Invalid request", content = @Content(schema = @Schema(example = "{ 'error': 'Invalid request parameters', 'message': 'Cannot mark listing as COMPLETED without a listing link'}")))
    public ResponseEntity<Void> changeListingStatus(@RequestBody @Valid ListingStatusChangeRequest request) {
        listingService.changeListingStatus(request.listingId(), request.status(), request.listingLink());
        return ResponseEntity.noContent().build();
    }

    /**
     * Assign listings to a user
     * @param request ListingAssignmentRequest
     * @return 204 No Content
     */
    @PatchMapping("/assign")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Assign listings to user", description = "Assign one or more listings to a user. Allowed role: ADMIN", tags = {"Listings"})
    @ApiResponse(responseCode = "204", description = "Listings assigned successfully")
    @ApiResponse(responseCode = "404", description = "User or listing not found", content = @Content(schema = @Schema(example = "{ 'error': 'Not Found', 'message': 'User or listing not found' }")))
    public ResponseEntity<Void> assignListingsToUser(@RequestBody @Valid ListingAssignmentRequest request) {
        listingService.assignListingsToUser(request.getListingIds(), request.getUserId());
        return ResponseEntity.noContent().build();
    }

    /**
     * Bulk update listings from Excel file
     * @param file Excel file containing listing updates (max 1000 rows, 10MB)
     * @return BulkListingUpdateResponse with processing results
     */
    @PostMapping("/bulk-upload")
    @PreAuthorize("hasAnyRole('ADMIN', 'LISTER')")
    @Operation(summary = "Bulk update listings from Excel", 
               description = "Upload Excel file to bulk update listing status from NA to COMPLETED. Users can only update listings assigned to them. Required columns: Folder Name, Marketplace, Listing Link. Optional: Style ID, Lot Number", 
               tags = {"Listings"})
    @ApiResponse(responseCode = "200", description = "Bulk update completed", content = @Content(schema = @Schema(implementation = BulkListingUpdateResponse.class)))
    @ApiResponse(responseCode = "400", description = "Invalid file format or validation errors", content = @Content(schema = @Schema(example = "{ 'error': 'Bad Request', 'message': 'Please upload a valid Excel file (.xlsx)' }")))
    @ApiResponse(responseCode = "403", description = "Forbidden - insufficient permissions")
    public ResponseEntity<BulkListingUpdateResponse> bulkUpdateFromExcel(
            @RequestParam("file") MultipartFile file) {
        
        // Validate file
        if (file.isEmpty()) {
            throw new IllegalArgumentException("Please upload a file");
        }
        
        String filename = file.getOriginalFilename();
        if (filename == null || !filename.toLowerCase().endsWith(".xlsx")) {
            throw new IllegalArgumentException("Please upload a valid Excel file (.xlsx)");
        }
        
        if (file.getSize() > 10 * 1024 * 1024) { // 10MB limit
            throw new IllegalArgumentException("File size cannot exceed 10MB");
        }
        
        BulkListingUpdateResponse response = bulkListingUpdateService.processExcelUpload(file);
        
        return ResponseEntity.ok(response);
    }

    /**
     * Download all images selected for listing for a specific listing as a zip file
     * @param listingId the ID of the listing
     * @return zip file containing all selected images
     */
    @GetMapping("/{listingId}/download-selected-images")
    @PreAuthorize("hasAnyRole('ADMIN', 'LISTER')")
    @Operation(summary = "Download selected images as zip", description = "Download all images selected for listing for a specific listing as a zip file. Allowed roles: ADMIN, LISTER", tags = {"Listings"})
    @ApiResponse(responseCode = "200", description = "Zip file containing selected images")
    @ApiResponse(responseCode = "404", description = "Listing not found or no selected images", content = @Content(schema = @Schema(example = "{ 'error': 'Not Found', 'message': 'Listing not found' }")))
    public ResponseEntity<Resource> downloadSelectedImagesAsZip(@PathVariable String listingId) {
        Resource zipResource = listingImageDownloadService.downloadSelectedImagesAsZip(listingId);
        
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + zipResource.getFilename() + "\"")
            .contentType(MediaType.APPLICATION_OCTET_STREAM)
            .body(zipResource);
    }
} 