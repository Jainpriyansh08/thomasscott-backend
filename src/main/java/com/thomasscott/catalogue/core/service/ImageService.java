package com.thomasscott.catalogue.core.service;

import java.util.List;

import com.thomasscott.catalogue.core.dtos.ImageDTO;
import com.thomasscott.catalogue.core.entities.Image;

public interface ImageService {
    /**
     * Creates a new image record
     *
     * @param folderId    the folder ID
     * @param tenantId    the tenant ID
     * @param s3Path      the S3 path of the image
     * @param aiGenerated whether the image is AI generated
     */
    void createImage(String folderId, Long tenantId, String s3Path, boolean aiGenerated);

    /**
     * Retrieves images by folder IDs
     *
     * @param folderIds the list of folder IDs
     * @return the list of images
     */
    List<ImageDTO> getImagesByFolderIds(List<String> folderIds);

    /**
     * Retrieves an image by its ID, or throws if not found
     * @param imageId the image ID
     * @return the image if found
     * @throws IllegalArgumentException if not found
     */
    Image getImageById(String imageId);

    /**
     * Marks images as selected for listing.
     * @param imageIds list of image IDs to mark
     */
    void markSelectedForListing(List<String> imageIds);

    /**
     * Marks images as deselected for listing.
     * @param imageIds list of image IDs to mark
     */
    void markDeselectedForListing(List<String> imageIds);

    void save(Image image);

    List<Image> findByCanvasJobImageIdAndSelectedForListing(Long canvasJobImageId, Boolean selectedForListing);

    /**
     * Retrieves all images selected for listing in a specific folder
     * @param folderId the folder ID
     * @return list of images selected for listing
     */
    List<Image> findSelectedForListingByFolderId(String folderId);
} 