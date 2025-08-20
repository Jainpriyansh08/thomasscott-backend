package com.thomasscott.catalogue.core.state.strategies;

import com.thomasscott.catalogue.core.entities.Folder;
import com.thomasscott.catalogue.core.entities.Folder.EnhancementStatus;
import com.thomasscott.catalogue.core.state.EnhancementStatusStrategy;
import java.util.Set;

public class NotAssignedEnhancementStrategy implements EnhancementStatusStrategy {
    @Override
    public EnhancementStatus getStatus() {
        return EnhancementStatus.NOT_ASSIGNED;
    }

    @Override
    public Set<EnhancementStatus> getAllowedNextStatuses() {
        return Set.of(EnhancementStatus.ASSIGNED_FOR_GENERATION);
    }

    @Override
    public void onTransition(Folder folder) {
        folder.setEnhancementStatus(EnhancementStatus.NOT_ASSIGNED);
    }
} 