package com.thomasscott.catalogue.marketplace.state;

import com.thomasscott.catalogue.marketplace.entities.Listing;
import com.thomasscott.catalogue.marketplace.repositories.ListingRepository;
import com.thomasscott.catalogue.core.service.UserStatusAuditService;

import org.springframework.stereotype.Component;
import java.util.EnumMap;
import java.util.Map;

@Component
public class ListingStatusStrategyFactory {
    private final Map<Listing.Status, ListingStatusStrategy> strategies = new EnumMap<>(Listing.Status.class);
    private final ListingRepository listingRepository;
    private final UserStatusAuditService auditService;

    public ListingStatusStrategyFactory(ListingRepository listingRepository, UserStatusAuditService auditService) {
        this.listingRepository = listingRepository;
        this.auditService = auditService;
        strategies.put(Listing.Status.NA, new NaListingStatusStrategy());
        strategies.put(Listing.Status.IN_PROGRESS, new InProgressListingStatusStrategy());
        strategies.put(Listing.Status.COMPLETED, new CompletedListingStatusStrategy(listingRepository, auditService));
    }

    public ListingStatusStrategy getStrategy(Listing.Status status) {
        ListingStatusStrategy strategy = strategies.get(status);
        if (strategy == null) {
            throw new IllegalArgumentException("No strategy found for status: " + status);
        }
        return strategy;
    }
} 