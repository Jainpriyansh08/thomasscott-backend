package com.thomasscott.catalogue.marketplace.services;

import com.thomasscott.catalogue.marketplace.dtos.ListingWithDetailsProjection;
import com.thomasscott.catalogue.marketplace.entities.Listing;
import com.thomasscott.catalogue.marketplace.dtos.ListingFilterDTO;
import com.thomasscott.catalogue.marketplace.dtos.PaginatedListingResponse;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ListingService {
    
    // Create listing entries for all applicable marketplaces when enhancement status becomes COMPLETED
    void createListingForFolder(String folderId);

    Page<ListingWithDetailsProjection> getAllListings(Pageable pageable);

    PaginatedListingResponse getAllListings(ListingFilterDTO filter, Pageable pageable);

    /**
     * Retrieves a listing by its ID, or throws if not found
     * @param listingId the listing ID
     * @return the listing if found
     * @throws jakarta.persistence.EntityNotFoundException if not found
     */
    Listing findById(String listingId);

    /**
     * Change the status of a listing and optionally update the listing link.
     * @param listingId the id of the listing
     * @param status the new status
     * @param listingLink the new listing link (optional, required if status is COMPLETED)
     */
    void changeListingStatus(String listingId, Listing.Status status, String listingLink);

    /**
     * Assigns listings to a user
     * @param listingIds the list of listing IDs to assign
     * @param userId the ID of the user to assign the listings to
     */
    void assignListingsToUser(List<String> listingIds, String userId);
} 