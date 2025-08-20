package com.thomasscott.catalogue.core.state.strategies;

import com.thomasscott.catalogue.core.entities.Folder;
import com.thomasscott.catalogue.core.entities.Folder.EnhancementStatus;
import com.thomasscott.catalogue.core.state.EnhancementStatusStrategy;
import com.thomasscott.catalogue.marketplace.services.ListingService;

import lombok.AllArgsConstructor;

import java.util.Set;

import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class ReadyForListingEnhancementStrategy implements EnhancementStatusStrategy {
    private final ListingService listingService;
    @Override
    public EnhancementStatus getStatus() {
        return EnhancementStatus.READY_FOR_LISTING;
    }

    @Override
    public Set<EnhancementStatus> getAllowedNextStatuses() {
        return Set.of(EnhancementStatus.LISTING_IN_PROGRESS);
    }

    @Override
    public void onTransition(Folder folder) {
        folder.setEnhancementStatus(EnhancementStatus.READY_FOR_LISTING);
        listingService.createListingForFolder(folder.getFolderId());
    }
} 