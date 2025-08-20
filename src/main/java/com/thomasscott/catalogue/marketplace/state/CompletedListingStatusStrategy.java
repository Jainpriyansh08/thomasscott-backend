package com.thomasscott.catalogue.marketplace.state;

import com.thomasscott.catalogue.marketplace.entities.Listing;
import com.thomasscott.catalogue.marketplace.repositories.ListingRepository;
import com.thomasscott.catalogue.core.service.UserStatusAuditService;
import com.thomasscott.catalogue.core.service.impl.UserStatusAuditServiceImpl;

import lombok.RequiredArgsConstructor;

import com.thomasscott.catalogue.core.entities.Folder.EnhancementStatus;
import java.util.List;

import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CompletedListingStatusStrategy implements ListingStatusStrategy {
    private final ListingRepository listingRepository;
    private final UserStatusAuditService auditService;

    @Override
    public void validateTransition(Listing listing, String listingLink) {
        if (listingLink == null || listingLink.isBlank()) {
            throw new IllegalArgumentException("Cannot mark listing as COMPLETED without a listing link");
        }

        // Validate that the listing link matches the marketplace domain
        String marketplaceName = listing.getMarketplace().getName().toLowerCase();
        String domain = switch (marketplaceName) {
            case "myntra" -> "myntra.com";
            case "amazon" -> "amazon.in";
            case "ajio" -> "ajio.com";
            case "flipkart" -> "flipkart.com";
            default -> throw new IllegalArgumentException("Unsupported marketplace: " + marketplaceName);
        };

        if (!listingLink.toLowerCase().contains(domain)) {
            throw new IllegalArgumentException("Listing link must be from " + domain + " for " + marketplaceName + " marketplace");
        }
    }

    @Override
    public void onTransition(Listing listing, String listingLink) {
        listing.setStatus(Listing.Status.COMPLETED);
        listing.setListingLink(listingLink);

        // if all listings for this folder are COMPLETED, set the folder's enhancement status to PRODUCT_LISTED
        // iterate over all listings for this folder and check if all are COMPLETED
        if (listing.getFolder() != null) {
            List<Listing> listings = listingRepository.findAllByFolder_FolderId(listing.getFolder().getFolderId());
            if (listings != null && listings.stream().allMatch(l -> l.getStatus() == Listing.Status.COMPLETED)) {
                EnhancementStatus oldStatus = listing.getFolder().getEnhancementStatus();
                listing.getFolder().setEnhancementStatus(EnhancementStatus.PRODUCT_LISTED);
                // Record the status change for audit tracking
                auditService.recordStatusChange(listing.getFolder(), 
                    UserStatusAuditServiceImpl.mapEnhancementStatus(oldStatus), 
                    UserStatusAuditServiceImpl.mapEnhancementStatus(EnhancementStatus.PRODUCT_LISTED),
                    null, null);
            }
        }
    }
} 