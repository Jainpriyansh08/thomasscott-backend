package com.thomasscott.catalogue.marketplace.services;

import com.thomasscott.catalogue.marketplace.dtos.BulkListingUpdateResponse;
import org.springframework.web.multipart.MultipartFile;

public interface BulkListingUpdateService {
    
    /**
     * Process Excel file and bulk update listing statuses from NA to COMPLETED
     * @param file Excel file containing listing updates
     * @return BulkListingUpdateResponse with processing results
     */
    BulkListingUpdateResponse processExcelUpload(MultipartFile file);
} 