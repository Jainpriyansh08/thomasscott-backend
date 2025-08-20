package com.thomasscott.catalogue.core.service.impl;

import com.thomasscott.catalogue.core.entities.Image;
import com.thomasscott.catalogue.core.repositories.ImageRepository;
import com.thomasscott.catalogue.canvas.repositories.CanvasJobImageRepository;
import com.thomasscott.catalogue.canvas.entities.CanvasJobImage;
import com.thomasscott.catalogue.core.service.ImageSelectionService;
import com.thomasscott.catalogue.core.service.S3Service;
import com.thomasscott.catalogue.core.service.ImageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.net.URI;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ImageSelectionServiceImpl implements ImageSelectionService {
    private final ImageService imageService;
    private final CanvasJobImageRepository canvasJobImageRepository;
    private final S3Service s3Service;
    private final ImageRepository imageRepository;

    @Override
    @Transactional
    public void selectImagesForListing(List<String> imageIds, List<Long> canvasImageIds) {
        // 1. Mark existing images as selected for listing
        if (imageIds != null && !imageIds.isEmpty()) {
            log.info("Marking {} images as selected for listing", imageIds.size());
            imageService.markSelectedForListing(imageIds);
        }

        // 2. Handle canvas images
        if (canvasImageIds != null && !canvasImageIds.isEmpty()) {
            log.info("Processing {} canvas images for selection", canvasImageIds.size());
            for (Long canvasImageId : canvasImageIds) {
                CanvasJobImage canvasJobImage = canvasJobImageRepository.findById(canvasImageId)
                    .orElseThrow(() -> new IllegalArgumentException("CanvasJobImage not found: " + canvasImageId));
                String imageUrl = canvasJobImage.getImageUrl();
                if (imageUrl == null || imageUrl.isEmpty()) {
                    log.warn("CanvasJobImage {} has no imageUrl", canvasImageId);
                    continue;
                }

                // Download image
                byte[] imageBytes = downloadImageFromUrl(imageUrl);
                if (imageBytes == null) {
                    log.warn("Failed to download image for CanvasJobImage {}", canvasImageId);
                    continue;
                }

                // create S3 path for the new image
                Image originalImage = canvasJobImage.getImage();
                String baseS3Key = (originalImage != null && originalImage.getS3Path() != null)
                    ? originalImage.getS3Path()
                    : "canvas/" + canvasJobImage.getId(); // fallback

                int dotIndex = baseS3Key.lastIndexOf('.');
                String s3Key = (dotIndex != -1 ? baseS3Key.substring(0, dotIndex) : baseS3Key)
                    + "_ai_" + canvasJobImage.getId() + "_" + System.currentTimeMillis() + ".jpg";

                // upload the image to S3
                s3Service.uploadImage(imageBytes, s3Key);

                // Save new Image entity
                Image image = Image.builder()
                    .imageId(java.util.UUID.randomUUID().toString())
                    .s3Path(s3Key)
                    .aiGenerated(true)
                    .selectedForListing(true)
                    .folderId(canvasJobImage.getFolder() != null ? canvasJobImage.getFolder().getFolderId() : null)
                    .canvasJobImageId(canvasJobImage.getId())
                    .build();
                imageRepository.save(image);
                log.info("Created new Image for CanvasJobImage {} with S3 path {}", canvasImageId, s3Key);
            }
        
        }
    }

    @Override
    @Transactional
    public void deselectImagesForListing(List<String> imageIds) {
        // 1. Mark existing images as deselected for listing
        if (imageIds != null && !imageIds.isEmpty()) {
            log.info("Marking {} images as deselected for listing", imageIds.size());
            imageService.markDeselectedForListing(imageIds);
        }
    }

    private byte[] downloadImageFromUrl(String imageUrl) {
        try (InputStream in = URI.create(imageUrl).toURL().openStream()) {
            return in.readAllBytes();
        } catch (Exception e) {
            log.error("Failed to download image from URL: {}", imageUrl, e);
            return null;
        }
    }
} 