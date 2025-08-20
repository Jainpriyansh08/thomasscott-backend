package com.thomasscott.catalogue.marketplace.state;

import com.thomasscott.catalogue.marketplace.entities.Listing;

public class NaListingStatusStrategy implements ListingStatusStrategy {
    @Override
    public void validateTransition(Listing listing, String listingLink) {
        if (listingLink != null && !listingLink.isBlank()) {
            throw new IllegalArgumentException("listingLink should not be provided when moving to N_A");
        }
    }

    @Override
    public void onTransition(Listing listing, String listingLink) {
        listing.setStatus(Listing.Status.NA);
        // Do not update listingLink
    }
} 