package com.thomasscott.catalogue.core.service;

import java.io.File;
import java.io.IOException;

import org.springframework.data.domain.Pageable;

import com.thomasscott.catalogue.core.dtos.response.PaginatedFolderWithImagesResponse;
import com.thomasscott.catalogue.core.dtos.request.FolderFilterDTO;

public interface ImageFolderService {
    /**
     * Processes the extracted directory and creates entries in folder and image tables
     * @param tempDir the temporary directory containing extracted files
     * @param tenantId the tenant ID
     * @param userId the user ID
     * @param uploadSessionId the upload session ID
     * @throws IOException if there's an error processing the files
     */
    void processExtractedDirectory(File tempDir, Long tenantId, String userId, String userName, String uploadSessionId) throws IOException;

    /**
     * Retrieves folders with images and filtering/search
     * @param filter the filter/search parameters
     * @param pageable the pagination information
     * @return the paginated response containing folders with images
     */
    PaginatedFolderWithImagesResponse getFoldersWithImages(FolderFilterDTO filter, Pageable pageable);
} 