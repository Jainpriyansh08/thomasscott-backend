package com.thomasscott.catalogue.core.service;

import org.springframework.web.multipart.MultipartFile;

import com.thomasscott.catalogue.core.dtos.request.GeneratePresignedUrlRequest;
import com.thomasscott.catalogue.core.dtos.request.UploadImagesRequest;
import com.thomasscott.catalogue.core.dtos.response.PresignedUrlResponse;

public interface FileService {
    /**
     * Generates a presigned URL for file upload and creates a new upload session.
     * @param request the request containing the file name and metadata
     * @return a presigned URL and upload session ID for the file upload
     */
    PresignedUrlResponse generatePresignedUrlForUpload(GeneratePresignedUrlRequest request);

    /**
     * Extracts zip contents and uploads images to S3
     * @param request the request containing the upload session ID
     */
    void uploadImages(UploadImagesRequest request);

    /**
     * Processes an Excel file, creates S3 folders for each styleId, and uploads images from links in the Excel.
     * @param username the username for folder naming
     * @param file the Excel file
     */
    void processExcelAndUploadImages(MultipartFile file);
} 