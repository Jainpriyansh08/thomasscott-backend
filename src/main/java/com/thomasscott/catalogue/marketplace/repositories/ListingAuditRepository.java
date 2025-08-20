package com.thomasscott.catalogue.marketplace.repositories;

import com.thomasscott.catalogue.marketplace.entities.ListingAudit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ListingAuditRepository extends JpaRepository<ListingAudit, Long> {
    
    /**
     * Find all audit logs for a specific listing, ordered by changed_at descending
     */
    List<ListingAudit> findByListing_ListingIdOrderByChangedAtDesc(String listingId);
    
    /**
     * Find all audit logs for a specific user (assigned_to), ordered by changed_at descending
     */
    List<ListingAudit> findByAssignedTo_UserIdOrderByChangedAtDesc(String userId);
    
    /**
     * Find all audit logs for a specific status
     */
    List<ListingAudit> findByNewStatusOrderByChangedAtDesc(ListingAudit.ListingAuditStatus status);
} 