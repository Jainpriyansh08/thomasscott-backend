package com.thomasscott.catalogue.marketplace.dtos;

import lombok.Data;
import lombok.Builder;

@Data
@Builder
public class ProcessingResult {
    private String folderName;
    private String marketplace;
    private ProcessingStatus status;    // SUCCESSFUL, FAILED, DUPLICATE
    private String errorMessage;        // Only for FAILED status
    private String listingId;           // For successful updates
    
    public enum ProcessingStatus {
        SUCCESSFUL, FAILED, DUPLICATE
    }
} 