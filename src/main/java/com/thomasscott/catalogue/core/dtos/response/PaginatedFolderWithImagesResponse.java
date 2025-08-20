package com.thomasscott.catalogue.core.dtos.response;

import java.util.List;
import lombok.Builder;
import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaginatedFolderWithImagesResponse {
    private List<FolderWithImagesDTO> content;
    private PaginationMetadata metadata;
} 