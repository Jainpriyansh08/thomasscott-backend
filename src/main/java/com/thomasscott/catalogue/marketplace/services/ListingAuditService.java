package com.thomasscott.catalogue.marketplace.services;

import com.thomasscott.catalogue.marketplace.dtos.ListingAuditDTO;

import java.util.List;

public interface ListingAuditService {
    
    /**
     * Get audit history for a specific listing
     * @param listingId the listing ID
     * @return list of audit logs ordered by changed_at descending
     */
    List<ListingAuditDTO> getAuditHistory(String listingId);
    
    /**
     * Get audit history for a specific user
     * @param userId the user ID
     * @return list of audit logs ordered by changed_at descending
     */
    List<ListingAuditDTO> getAuditHistoryByUser(String userId);
} 