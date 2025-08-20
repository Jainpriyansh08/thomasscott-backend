package com.thomasscott.catalogue.marketplace.dtos;

import com.thomasscott.catalogue.marketplace.entities.Listing;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ListingStatusChangeRequest(
    @NotBlank(message = "listingId cannot be blank") String listingId,
    @NotNull(message = "status cannot be null") Listing.Status status,
    String listingLink // Optional, but required if status is COMPLETED
) {} 