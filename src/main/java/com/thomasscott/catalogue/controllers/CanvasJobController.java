package com.thomasscott.catalogue.controllers;

import com.thomasscott.catalogue.canvas.dtos.CanvasJobInitiateRequest;
import com.thomasscott.catalogue.canvas.dtos.CanvasJobInitiateResponse;
import com.thomasscott.catalogue.canvas.services.CanvasJobOrchestratorService;
import com.thomasscott.catalogue.canvas.dtos.CanvasJobCallbackRequest;
import com.thomasscott.catalogue.canvas.services.CanvasJobService;
import com.thomasscott.catalogue.config.TenantContext;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import lombok.RequiredArgsConstructor;
import com.thomasscott.catalogue.canvas.dtos.CanvasJobImagesRequest;
import com.thomasscott.catalogue.canvas.dtos.CanvasJobImagesResponse;
import com.thomasscott.catalogue.canvas.services.CanvasJobImageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

@RestController
@RequestMapping("/api/v1/canvas-job")
@RequiredArgsConstructor
@Slf4j
public class CanvasJobController {
    private final CanvasJobOrchestratorService canvasJobOrchestratorService;
    private final CanvasJobImageService canvasJobImageService;
    private final CanvasJobService canvasJobService;

    @PostMapping("/initiate")
    public ResponseEntity<CanvasJobInitiateResponse> initiateCanvasJob(@RequestBody CanvasJobInitiateRequest request) {
        CanvasJobInitiateResponse response = canvasJobOrchestratorService.initiateCanvasJob(request);
        return ResponseEntity.ok(response);
    }

    /**
     * Callback endpoint for receiving execution results from the external client (WeShop).
     * <p>
     * This endpoint is called by the client when image generation tasks are completed.
     * It expects a specific JSON payload (see CanvasJobCallbackRequest) and will persist
     * the results in the CanvasJobImage table, but only if no images have already been saved
     * for the given executionId.
     * <p>
     * Security: Only requests from a specific set of IPs (checked via X-Forwarded-For or remote address)
     * are allowed. All others receive a 403 FORBIDDEN.
     * <p>
     * On success, returns plain text "SUCCESS". If the executionId is not found in the jobs table,
     * the request will fail with an error (handled globally).
     *
     * @param callbackRequest the callback payload from the shop
     * @param request the HttpServletRequest (used to extract source IP)
     * @return plain text "SUCCESS" if processed
     */
    @PostMapping(value = "/callback", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<String> handleCanvasJobCallback( @RequestParam("tenantId") String tenantId, @RequestBody CanvasJobCallbackRequest callbackRequest, HttpServletRequest request) {
        // Extract the remote address, preferring X-Forwarded-For if present
        log.info("Received request - {} {}", callbackRequest, request);
        String remoteAddr = request.getHeader("X-Forwarded-For");
        if (remoteAddr == null) {
            remoteAddr = request.getRemoteAddr();
        } else {
            // X-Forwarded-For can be a comma-separated list; take the first IP
            remoteAddr = remoteAddr.split(",")[0].trim();
        }
        TenantContext.setCurrentTenant(tenantId);
        try {
            // Delegate to the orchestrator service for all business logic and persistence
            canvasJobOrchestratorService.processCallback(callbackRequest, remoteAddr);
        } finally {
            TenantContext.clear();
        }
        // Always return plain text SUCCESS on success
        return ResponseEntity.ok("SUCCESS");
    }

    /**
     * Retrieves generated images grouped by folder and original image for the given folder IDs.
     *
     * @param request the request body containing a list of folderIds
     * @return hierarchical response of folders, original images, and generated images
     */
    @PostMapping(value = "/images", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CanvasJobImagesResponse> getGeneratedImages(@RequestBody CanvasJobImagesRequest request) {
        CanvasJobImagesResponse response = canvasJobOrchestratorService.getGeneratedImagesByFolderIds(request);
        return ResponseEntity.ok(response);
    }

    @Operation(
        summary = "Delete a CanvasJobImage by ID",
        description = "Deletes a CanvasJobImage entity from the database by its unique ID. This is a hard delete operation."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "CanvasJobImage deleted successfully"),
        @ApiResponse(responseCode = "404", description = "CanvasJobImage not found")
    })
    @DeleteMapping("/image/{id}")
    public ResponseEntity<Void> deleteCanvasJobImage(
            @Parameter(description = "ID of the CanvasJobImage to delete", required = true)
            @PathVariable Long id) {
        // You may want to add error handling for not found, but this is the basic version
        canvasJobImageService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
} 