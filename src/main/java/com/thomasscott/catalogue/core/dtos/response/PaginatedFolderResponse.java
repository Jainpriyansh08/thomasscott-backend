package com.thomasscott.catalogue.core.dtos.response;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class PaginatedFolderResponse {
    private List<FolderDTO> content;
    private PaginationMetadata metadata;
} 