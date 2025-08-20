package com.thomasscott.catalogue.core.dtos.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.util.List;

import com.thomasscott.catalogue.core.entities.Folder;

@Data
@AllArgsConstructor
public class FolderWithImagesDTO {
    private String folderId;
    private String name;
    private List<ImageDTO> images;
    private Folder.ListingStatus listingStatus;
    private Folder.EnhancementStatus enhancementStatus;
    private String assignedTo;


    @Data
    @AllArgsConstructor
    public static class ImageDTO {
        private String imageId;
        private String s3Path;
        private Boolean aiGenerated;
        private Boolean selectedForListing;
    }
}