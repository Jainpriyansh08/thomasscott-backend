package com.thomasscott.catalogue.core.service.impl;

import com.thomasscott.catalogue.core.entities.Image;
import com.thomasscott.catalogue.core.service.ListingImageDownloadService;
import com.thomasscott.catalogue.core.service.S3Service;
import com.thomasscott.catalogue.core.service.ImageService;
import com.thomasscott.catalogue.marketplace.entities.Listing;
import com.thomasscott.catalogue.marketplace.services.ListingService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Slf4j
@Service
@RequiredArgsConstructor
public class ListingImageDownloadServiceImpl implements ListingImageDownloadService {
    
    private final ListingService listingService;
    private final ImageService imageService;
    private final S3Service s3Service;

    @Override
    public Resource downloadSelectedImagesAsZip(String listingId) {
        log.info("Starting download of selected images for listing: {}", listingId);
        
        // Find the listing using service
        Listing listing = listingService.findById(listingId);
        log.debug("Found listing: {} for folder: {}", listingId, listing.getFolder().getFolderId());

        // Get the folder ID from the listing
        String folderId = listing.getFolder().getFolderId();

        // Find all images selected for listing in this folder using service
        List<Image> selectedImages = imageService.findSelectedForListingByFolderId(folderId);
        log.info("Found {} images selected for listing in folder: {}", selectedImages.size(), folderId);

        if (selectedImages.isEmpty()) {
            log.warn("No images selected for listing found in folder: {}", folderId);
            throw new EntityNotFoundException("No images selected for listing found in this folder");
        }

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             ZipOutputStream zos = new ZipOutputStream(baos)) {

            log.info("Creating zip file with {} images", selectedImages.size());
            
            for (Image image : selectedImages) {
                log.info("Processing image: {} with S3 path: {}", image.getImageId(), image.getS3Path());
                
                // Download image from S3 using S3Service
                try (InputStream imageStream = s3Service.downloadFile(image.getS3Path())) {
                    // Create zip entry with the original filename
                    String fileName = image.getS3Path().substring(image.getS3Path().lastIndexOf('/') + 1);
                    ZipEntry zipEntry = new ZipEntry(fileName);
                    zos.putNextEntry(zipEntry);

                    // Copy S3 object content to zip
                    imageStream.transferTo(zos);
                    zos.closeEntry();
                    
                    log.debug("Successfully added image: {} to zip", fileName);
                }
            }

            zos.finish();
            byte[] zipBytes = baos.toByteArray();
            
            log.info("Successfully created zip file for listing: {} with {} images, size: {} bytes", 
                    listingId, selectedImages.size(), zipBytes.length);

            return new ByteArrayResource(zipBytes) {
                @Override
                public String getFilename() {
                    return listing.getFolder().getName() + "_selected_images.zip";
                }
            };

        } catch (IOException e) {
            log.error("Error creating zip file for listing {}: {}", listingId, e.getMessage(), e);
            throw new RuntimeException("Failed to create zip file", e);
        }
    }
} 