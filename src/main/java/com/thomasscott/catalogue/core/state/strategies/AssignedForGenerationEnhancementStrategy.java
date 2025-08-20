package com.thomasscott.catalogue.core.state.strategies;

import com.thomasscott.catalogue.core.entities.Folder;
import com.thomasscott.catalogue.core.entities.Folder.EnhancementStatus;
import com.thomasscott.catalogue.core.state.EnhancementStatusStrategy;
import java.util.Set;

public class AssignedForGenerationEnhancementStrategy implements EnhancementStatusStrategy {
    @Override
    public EnhancementStatus getStatus() {
        return EnhancementStatus.ASSIGNED_FOR_GENERATION;
    }

    @Override
    public Set<EnhancementStatus> getAllowedNextStatuses() {
        return Set.of(EnhancementStatus.AI_GENERATION_IN_PROGRESS);
    }

    @Override
    public void onTransition(Folder folder) {
        // Validate that the folder is assigned to someone
        if (folder.getAssignedTo() == null || folder.getAssignedTo().isBlank()) {
            throw new IllegalStateException("Cannot transition to ASSIGNED_FOR_GENERATION status without assigning the folder to someone");
        }
        folder.setEnhancementStatus(EnhancementStatus.ASSIGNED_FOR_GENERATION);
    }
} 