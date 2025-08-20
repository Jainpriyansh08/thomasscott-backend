package com.thomasscott.catalogue.marketplace.dtos;

import lombok.Data;
import java.time.Instant;

@Data
public class ListingResponseDTO {
    private String listingId;
    private String folderId;
    private String name;
    private MarketplaceDTO marketplace;
    private AssignedToDTO assignedTo;
    private String listingStatus;
    private Instant createdAt;
    private Instant updatedAt;
    private String listingLink;

    @Data
    public static class MarketplaceDTO {
        private String name;
    }

    @Data
    public static class AssignedToDTO {
        private String userId;
        private String name;
    }
} 