package com.thomasscott.catalogue.core.service.impl;

import com.thomasscott.catalogue.core.dtos.ImageDTO;
import com.thomasscott.catalogue.core.dtos.request.FolderFilterDTO;
import com.thomasscott.catalogue.core.dtos.response.FolderDTO;
import com.thomasscott.catalogue.core.dtos.response.FolderWithImagesDTO;
import com.thomasscott.catalogue.core.dtos.response.PaginatedFolderResponse;
import com.thomasscott.catalogue.core.dtos.response.PaginatedFolderWithImagesResponse;
import com.thomasscott.catalogue.core.entities.Folder;
import com.thomasscott.catalogue.core.service.FolderService;
import com.thomasscott.catalogue.core.service.ImageFolderService;
import com.thomasscott.catalogue.core.service.ImageService;
import com.thomasscott.catalogue.core.service.S3Service;
import com.thomasscott.catalogue.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.thomasscott.catalogue.core.filter.ImageFilterStrategy;

@Slf4j
@Service
@RequiredArgsConstructor
public class ImageFolderServiceImpl implements ImageFolderService {

    private final FolderService folderService;
    private final ImageService imageService;
    private final SecurityUtils securityUtils;
    private final S3Service s3Service;
    private final ImageFilterStrategy imageFilterStrategy;

    @Override
    @Transactional
    public void processExtractedDirectory(File tempDir, Long tenantId, String userId, String userName, String uploadSessionId) throws IOException {
    
        Map<Path, Folder> folderMap = new HashMap<>();
        Map<Folder, Integer> folderImageCounts = new HashMap<>();
        Path tempDirPath = tempDir.toPath();

        // --- Find the actual root directory of extracted content ---
        Path rootPath;
        try (var stream = Files.list(tempDirPath)) {
            List<Path> subDirs = stream.filter(Files::isDirectory).collect(Collectors.toList());
            if (subDirs.size() == 1) {
                rootPath = subDirs.get(0);
                log.info("Found single extracted content directory: {}", rootPath);
            } else if (subDirs.isEmpty()) {
                log.warn("No subdirectory found in temp directory: {}. Assuming files extracted directly. Using temp dir as root.", tempDirPath);
                rootPath = tempDirPath;
            } else {
                log.error("Multiple subdirectories found in temp directory: {}. Cannot determine the correct root.", subDirs);
                throw new IOException("Ambiguous extracted content: Multiple root directories found in " + tempDirPath);
            }
        } catch (IOException e) {
            log.error("Error listing contents of temp directory: {}", tempDirPath, e);
            throw e;
        }

        log.info("Starting processing for root path: {}, Session ID: {}", rootPath, uploadSessionId);

        // First pass: create all folders hierarchically
        Files.walk(rootPath)
            .filter(Files::isDirectory)
            .forEach(dirPath -> {
                try {
                    Path relativePath = rootPath.relativize(dirPath);
                    // Skip the root directory itself and any empty paths
                    if (relativePath.getNameCount() == 0 || rootPath.getFileName().equals(dirPath.getFileName())) {
                        return;
                    }

                    String folderName = dirPath.getFileName().toString();
                    log.info("Creating folder entry for: {}", folderName);

                    // Create folder entry
                    Folder folder = folderService.createFolder(tenantId, uploadSessionId, null, userId, folderName);
                    folderMap.put(relativePath, folder);
                    folderImageCounts.put(folder, 0); // Initialize count to 0
                    log.info("Created folder entry: {} with ID: {}", folderName, folder.getFolderId());

                } catch (Exception e) {
                    log.error("Error processing directory: {}", dirPath, e);
                    throw new RuntimeException("Failed to process directory: " + dirPath, e);
                }
            });

        log.info("Created {} folder entries", folderMap.size());

        // Second pass: process all files and associate with their parent folders
        Files.walk(rootPath)
            .filter(Files::isRegularFile)
            .forEach(filePath -> {
                try {
                    // Get the relative path from tempDir to include the root directory name
                    Path relativePath = tempDirPath.relativize(filePath);
                    Path parentDirPath = rootPath.relativize(filePath.getParent());
                    String fileName = filePath.getFileName().toString();

                    // if file type is not image, skip
                    if (!fileName.endsWith(".jpg") && !fileName.endsWith(".jpeg") && !fileName.endsWith(".png") && !fileName.endsWith(".gif") && !fileName.endsWith(".bmp") && !fileName.endsWith(".tiff") && !fileName.endsWith(".webp")) {
                        log.info("Skipping non-image file: {}", fileName);
                        return;
                    }

                    // Find the parent folder - if parentDirPath is empty, it means the file is directly in root
                    Folder parentFolder = null;
                    if (parentDirPath.getNameCount() > 0) {
                        parentFolder = folderMap.get(parentDirPath);
                        if (parentFolder == null) {
                            log.error("Could not find parent folder for file: {}. Parent path: {}", filePath, parentDirPath);
                            throw new RuntimeException("Parent folder not found for file: " + fileName);
                        }
                    }

                    // Generate the full S3 path - now includes the root directory name
                    // Format: tenants/{tenantId}/uploads/{userName}_{rootDirName}/{subfolders}/{fileName}
                    String s3Path = String.format("tenants/%d/uploads/%s_%s",
                        tenantId, 
                        userName, 
                        relativePath.toString().replace("\\", "/"));

                    // Create image entry with the full S3 path
                    if (parentFolder != null) {
                        imageService.createImage(parentFolder.getFolderId(), tenantId, s3Path, false);
                        // Increment the folder's image count in our tracking map
                        folderImageCounts.merge(parentFolder, 1, Integer::sum);
                        log.info("Created image entry for file: {} in folder: {} with S3 path: {}", 
                            fileName, parentFolder.getName(), s3Path);
                    }

                } catch (Exception e) {
                    log.error("Error processing file: {}", filePath, e);
                    throw new RuntimeException("Failed to process file: " + filePath, e);
                }
            });

        // Update all folder image counts in a single batch
        folderImageCounts.forEach((folder, count) -> {
            folder.setImageCount(count);
            folderService.updateFolder(folder);
            log.info("Updated folder {} with {} images", folder.getName(), count);
        });

        log.info("Successfully processed all files and folders in directory: {}", rootPath);
    }

    // get all folderIds from paginated response
    // get all images for each folderId
    // return a list of folderWithImagesDTOs
    @Override
    @Transactional(readOnly = true)
    public PaginatedFolderWithImagesResponse getFoldersWithImages(FolderFilterDTO filter, Pageable pageable) {
        PaginatedFolderResponse paginatedFolderResponse;
        if (securityUtils.isAdmin()) {
            paginatedFolderResponse = folderService.getFolders(filter, pageable);
        } else {
            String userId = securityUtils.getCurrentUserId();
            filter.setAssignedTo(Collections.singletonList(userId)); // force filter by current user
            paginatedFolderResponse = folderService.getFolders(filter, pageable);
        }
        List<String> folderIds = paginatedFolderResponse.getContent().stream().map(FolderDTO::folderId).collect(Collectors.toList());
        List<ImageDTO> images = imageService.getImagesByFolderIds(folderIds);
        
        // Use injected strategy for filtering
        images = images.stream()
            .filter(imageFilterStrategy::shouldKeep)
            .collect(Collectors.toList());

        // Group images by folderId for filtering
        Map<String, List<ImageDTO>> imagesByFolder = images.stream()
            .collect(Collectors.groupingBy(ImageDTO::getFolderId));

        List<FolderWithImagesDTO> folderWithImagesList = paginatedFolderResponse.getContent().stream()
            .map(folder -> {
                List<ImageDTO> folderImages = imagesByFolder.getOrDefault(folder.folderId(), Collections.emptyList());
                // If folder status is IMAGES_FINALIZED or after, filter for selectedForListing only
                if (folder.enhancementStatus() != null &&
                    folder.enhancementStatus().ordinal() >= Folder.EnhancementStatus.IMAGES_FINALIZED.ordinal()) {
                    folderImages = folderImages.stream()
                        .filter(img -> Boolean.TRUE.equals(img.getSelectedForListing()))
                        .collect(Collectors.toList());
                }
                List<String> s3Paths = folderImages.stream()
                    .map(ImageDTO::getS3Path)
                    .filter(path -> path != null && !path.isEmpty())
                    .collect(Collectors.toList());
                Map<String, String> s3PathToUrl = s3Service.generatePresignedGetUrls(s3Paths);
                List<FolderWithImagesDTO.ImageDTO> imageDTOs = folderImages.stream()
                    .map(img -> new FolderWithImagesDTO.ImageDTO(
                        img.getImageId(),
                        img.getS3Path() != null ? s3PathToUrl.get(img.getS3Path()) : null,
                        img.getAiGenerated(),
                        img.getSelectedForListing()
                    ))
                    .collect(Collectors.toList());
                return new FolderWithImagesDTO(
                    folder.folderId(),
                    folder.name(),
                    imageDTOs,
                    folder.listingStatus(),
                    folder.enhancementStatus(),
                    folder.assignedTo()
                );
            })
            .collect(Collectors.toList());
        return new PaginatedFolderWithImagesResponse(folderWithImagesList, paginatedFolderResponse.getMetadata());
    }
} 