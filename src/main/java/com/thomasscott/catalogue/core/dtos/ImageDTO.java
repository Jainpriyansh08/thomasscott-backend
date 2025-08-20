package com.thomasscott.catalogue.core.dtos;

import lombok.Builder;
import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ImageDTO {
    private String imageId;
    private String s3Path;
    private Boolean aiGenerated;
    private String folderId;
    private Boolean selectedForListing;
}