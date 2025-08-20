package com.thomasscott.catalogue.marketplace.state;

import com.thomasscott.catalogue.marketplace.entities.Listing;

public interface ListingStatusStrategy {
    void validateTransition(Listing listing, String listingLink);
    void onTransition(Listing listing, String listingLink);
} 