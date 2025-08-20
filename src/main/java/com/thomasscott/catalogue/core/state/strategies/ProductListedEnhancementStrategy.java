package com.thomasscott.catalogue.core.state.strategies;

import com.thomasscott.catalogue.core.entities.Folder;
import com.thomasscott.catalogue.core.entities.Folder.EnhancementStatus;
import com.thomasscott.catalogue.core.state.EnhancementStatusStrategy;
import java.util.Set;

public class ProductListedEnhancementStrategy implements EnhancementStatusStrategy {
    @Override
    public EnhancementStatus getStatus() {
        return EnhancementStatus.PRODUCT_LISTED;
    }

    @Override
    public Set<EnhancementStatus> getAllowedNextStatuses() {
        return Set.of(EnhancementStatus.PRODUCT_LISTED); // No going back
    }

    @Override
    public void onTransition(Folder folder) {
        folder.setEnhancementStatus(EnhancementStatus.PRODUCT_LISTED);
    }
} 