package com.thomasscott.catalogue.core.state.strategies;

import com.thomasscott.catalogue.core.entities.Folder;
import com.thomasscott.catalogue.core.entities.Folder.EnhancementStatus;
import com.thomasscott.catalogue.core.state.EnhancementStatusStrategy;
import java.util.Set;

public class AiGenerationInProgressEnhancementStrategy implements EnhancementStatusStrategy {
    @Override
    public EnhancementStatus getStatus() {
        return EnhancementStatus.AI_GENERATION_IN_PROGRESS;
    }

    @Override
    public Set<EnhancementStatus> getAllowedNextStatuses() {
        return Set.of(EnhancementStatus.IMAGES_FINALIZED);
    }

    @Override
    public void onTransition(Folder folder) {
        folder.setEnhancementStatus(EnhancementStatus.AI_GENERATION_IN_PROGRESS);
    }
} 