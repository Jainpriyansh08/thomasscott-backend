package com.thomasscott.catalogue.core.state;

import com.thomasscott.catalogue.core.entities.Folder.EnhancementStatus;
import com.thomasscott.catalogue.core.state.strategies.*;
import com.thomasscott.catalogue.marketplace.services.ListingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.Map;
import jakarta.annotation.PostConstruct;

@Component
@RequiredArgsConstructor
public class EnhancementStatusStrategyFactory {
    private final ListingService listingService;
    private final Map<EnhancementStatus, EnhancementStatusStrategy> strategies = new EnumMap<>(EnhancementStatus.class);

    @PostConstruct
    public void init() {
        strategies.put(EnhancementStatus.NOT_ASSIGNED, new NotAssignedEnhancementStrategy());
        strategies.put(EnhancementStatus.ASSIGNED_FOR_GENERATION, new AssignedForGenerationEnhancementStrategy());
        strategies.put(EnhancementStatus.AI_GENERATION_IN_PROGRESS, new AiGenerationInProgressEnhancementStrategy());
        strategies.put(EnhancementStatus.IMAGES_FINALIZED, new ImagesFinalizedEnhancementStrategy());
        strategies.put(EnhancementStatus.QA_QC_IN_PROGRESS, new QaQcInProgressEnhancementStrategy());
        strategies.put(EnhancementStatus.READY_FOR_LISTING, new ReadyForListingEnhancementStrategy(listingService));
        strategies.put(EnhancementStatus.LISTING_IN_PROGRESS, new ListingInProgressEnhancementStrategy());
        strategies.put(EnhancementStatus.PRODUCT_LISTED, new ProductListedEnhancementStrategy());
    }

    public EnhancementStatusStrategy getStrategy(EnhancementStatus status) {
        EnhancementStatusStrategy strategy = strategies.get(status);
        if (strategy == null) {
            throw new IllegalArgumentException("No strategy found for status: " + status);
        }
        return strategy;
    }

    public boolean isTransitionAllowed(EnhancementStatus from, EnhancementStatus to) {
        return getStrategy(from).getAllowedNextStatuses().contains(to);
    }
} 