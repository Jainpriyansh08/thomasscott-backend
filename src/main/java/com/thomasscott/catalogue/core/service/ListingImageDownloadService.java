package com.thomasscott.catalogue.core.service;

import org.springframework.core.io.Resource;

/**
 * Service for downloading listing images as zip files
 */
public interface ListingImageDownloadService {
    
    /**
     * Downloads all images selected for listing for a specific listing as a zip file
     * @param listingId the ID of the listing
     * @return a Resource containing the zip file
     */
    Resource downloadSelectedImagesAsZip(String listingId);
} 