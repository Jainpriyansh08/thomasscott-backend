package com.thomasscott.catalogue.core.dtos.response;

import com.thomasscott.catalogue.core.entities.Folder;
import java.time.Instant;

public record FolderDTO(
    String folderId,
    String name,
    String assignedTo,
    Folder.ListingStatus listingStatus,
    Folder.EnhancementStatus enhancementStatus,
    int imageCount,
    Instant createdAt,
    Instant updatedAt
) {}
