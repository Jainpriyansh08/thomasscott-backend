package com.thomasscott.catalogue.marketplace.state;

import com.thomasscott.catalogue.core.entities.Folder.EnhancementStatus;
import com.thomasscott.catalogue.marketplace.entities.Listing;

public class InProgressListingStatusStrategy implements ListingStatusStrategy {
    @Override
    public void validateTransition(Listing listing, String listingLink) {
        if (listingLink != null && !listingLink.isBlank()) {
            throw new IllegalArgumentException("listingLink should not be provided when moving to IN_PROGRESS");
        }
    }

    @Override
    public void onTransition(Listing listing, String listingLink) {
        listing.setStatus(Listing.Status.IN_PROGRESS);
        if (listing.getFolder() != null && (listing.getFolder().getEnhancementStatus() == EnhancementStatus.READY_FOR_LISTING || listing.getFolder().getEnhancementStatus() == EnhancementStatus.LISTING_IN_PROGRESS)) {
            listing.getFolder().setEnhancementStatus(EnhancementStatus.LISTING_IN_PROGRESS);
        } else {
            throw new IllegalArgumentException("Folder is not ready for listing");
        }
        // Do not update listingLink
    }
} 