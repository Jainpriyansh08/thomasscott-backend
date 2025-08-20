package com.thomasscott.catalogue.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.thomasscott.catalogue.core.service.FileService;
import com.thomasscott.catalogue.core.dtos.request.GeneratePresignedUrlRequest;
import com.thomasscott.catalogue.core.dtos.request.UploadImagesRequest;
import com.thomasscott.catalogue.core.dtos.response.PresignedUrlResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;

@RestController
@RequestMapping("/api/v1/files")
@RequiredArgsConstructor
@Slf4j
public class FileController {

    private final FileService fileService;

    /**
     * Creates a new upload session in pending status and generates a presigned URL for file upload.
     * @param request the request containing the file name
     * @return a presigned URL and upload session ID for the file upload  
     */
    @PostMapping("/upload-session")
    @Operation(summary = "Create upload session", description = "Generate a presigned URL for file upload", tags = {"File"})
    public ResponseEntity<PresignedUrlResponse> createUploadSession(
            @Parameter(description = "Generate presigned URL request body", required = true) @Valid @RequestBody GeneratePresignedUrlRequest request) {
        
        PresignedUrlResponse response = fileService.generatePresignedUrlForUpload(request);
        return ResponseEntity.ok(response);
    }

    /**
     * Extracts zip contents and uploads images to S3.
     * Also changes the upload session status to processed and creates folder andimage entries in the database.
     * @param request the request containing the upload session ID
     * @return 200 OK if successful
     */
    @PostMapping("/upload-images")
    @Operation(summary = "Upload images", description = "Extract zip contents and upload images to S3", tags = {"File"})
    public ResponseEntity<Void> uploadImages(
            @Parameter(description = "Upload images request body", required = true) @Valid @RequestBody UploadImagesRequest request) {
        fileService.uploadImages(request);
        return ResponseEntity.ok().build();
    }

    /**
     * Processes an Excel file, creates S3 folders for each styleId, and uploads images from links in the Excel.
     * @param username the username for folder naming
     * @param file the Excel file
     * @return 200 OK if successful
     */
    @PostMapping("/upload-excel")
    @Operation(summary = "Upload Excel", description = "Process Excel and upload images to S3", tags = {"File"})
    public ResponseEntity<Void> uploadExcel(
            @Parameter(description = "Excel file", required = true) @RequestParam("file") MultipartFile file) {
        fileService.processExcelAndUploadImages(file);
        return ResponseEntity.ok().build();
    }
}
