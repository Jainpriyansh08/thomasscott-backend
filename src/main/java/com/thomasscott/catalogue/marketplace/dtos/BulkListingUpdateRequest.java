package com.thomasscott.catalogue.marketplace.dtos;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BulkListingUpdateRequest {
    private String folderName;      // Primary identifier - what users see in UI
    private String styleId;         // Optional field
    private String marketplace;     // Required - Amazon, Myntra, Ajio
    private String listingLink;     // Required - will be validated against marketplace domain
    private String lotNumber;       // Optional field
} 