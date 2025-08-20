package com.thomasscott.catalogue.marketplace.dtos;

import lombok.Data;
import lombok.Builder;

import java.util.List;

@Data
@Builder
public class BulkListingUpdateResponse {
    private int totalProcessed;
    private int successfulCount;
    private int failedCount;
    private int duplicateCount;
    private List<ProcessingResult> results;
    private String processingTimeMs;    // Processing time in milliseconds
} 