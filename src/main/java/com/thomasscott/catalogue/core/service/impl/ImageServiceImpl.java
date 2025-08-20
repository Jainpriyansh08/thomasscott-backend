package com.thomasscott.catalogue.core.service.impl;

import com.thomasscott.catalogue.core.dtos.ImageDTO;
import com.thomasscott.catalogue.core.entities.Image;
import com.thomasscott.catalogue.core.mappers.ImageMapper;
import com.thomasscott.catalogue.core.repositories.ImageRepository;
import com.thomasscott.catalogue.core.service.ImageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ImageServiceImpl implements ImageService {

    private final ImageRepository imageRepository;
    private final ImageMapper imageMapper;


    @Override
    @Transactional
    public void createImage(String folderId, Long tenantId, String s3Path, boolean aiGenerated) {
        log.info("Creating image for folder: {}, tenant: {}", folderId, tenantId);
        
        Image image = Image.builder()
                .imageId(UUID.randomUUID().toString())
                .folderId(folderId)
                .s3Path(s3Path)
                .aiGenerated(aiGenerated)
                .aiGenerationCount(aiGenerated ? -1 : 0)
                .build();

        imageRepository.save(image);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ImageDTO> getImagesByFolderIds(List<String> folderIds) {
        log.debug("Getting images by folder IDs: {}", folderIds);
        List<Image> images = imageRepository.findImagesByFolderIds(folderIds);
        return imageMapper.toImageDTOList(images);
    }

    @Override
    @Transactional(readOnly = true)
    public Image getImageById(String imageId) {
        return imageRepository.findById(imageId)
                .orElseThrow(() -> new IllegalArgumentException("Image not found: " + imageId));
    }

    @Override
    @Transactional
    public void markSelectedForListing(List<String> imageIds) {
        imageRepository.markSelectedForListing(imageIds);
    }

    @Override
    @Transactional
    public void markDeselectedForListing(List<String> imageIds) {
        imageRepository.markDeselectedForListing(imageIds);
    }

    @Override
    @Transactional
    public void save(Image image) {
        imageRepository.save(image);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Image> findByCanvasJobImageIdAndSelectedForListing(Long canvasJobImageId, Boolean selectedForListing) {
        return imageRepository.findByCanvasJobImageIdAndSelectedForListing(canvasJobImageId, selectedForListing);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Image> findSelectedForListingByFolderId(String folderId) {
        log.debug("Finding images selected for listing in folder: {}", folderId);
        return imageRepository.findByFolderIdAndSelectedForListingTrueOrderByCreatedAtAsc(folderId);
    }
} 