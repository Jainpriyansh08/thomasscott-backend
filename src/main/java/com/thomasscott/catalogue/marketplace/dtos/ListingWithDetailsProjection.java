package com.thomasscott.catalogue.marketplace.dtos;

import org.springframework.beans.factory.annotation.Value;

public interface ListingWithDetailsProjection {
    String getListingId();
    @Value("#{target.folder.folderId}")
    String getFolderId();
    @Value("#{target.folder.name}")
    String getName();
    String getListingLink();
    String getStatus();
    MarketplaceInfo getMarketplace();
    AssignedToInfo getAssignedTo();

    interface MarketplaceInfo {
        String getMarketplaceId();
        String getName();
    }

    interface AssignedToInfo {
        String getUserId();
        String getName();
    }
} 