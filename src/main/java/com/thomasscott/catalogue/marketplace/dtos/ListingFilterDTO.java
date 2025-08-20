package com.thomasscott.catalogue.marketplace.dtos;

import lombok.Data;
import java.time.Instant;
import com.thomasscott.catalogue.marketplace.entities.Listing;

@Data
public class ListingFilterDTO {
    private Instant startDate;
    private Instant endDate;
    private String assignedTo; // userId
    private Listing.Status status;
} 