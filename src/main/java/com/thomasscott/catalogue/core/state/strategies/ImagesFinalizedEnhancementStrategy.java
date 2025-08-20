package com.thomasscott.catalogue.core.state.strategies;

import com.thomasscott.catalogue.core.entities.Folder;
import com.thomasscott.catalogue.core.entities.Folder.EnhancementStatus;
import com.thomasscott.catalogue.core.state.EnhancementStatusStrategy;

import lombok.AllArgsConstructor;

import java.util.Set;

import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class ImagesFinalizedEnhancementStrategy implements EnhancementStatusStrategy {

    @Override
    public EnhancementStatus getStatus() {
        return EnhancementStatus.IMAGES_FINALIZED;
    }

    @Override
    public Set<EnhancementStatus> getAllowedNextStatuses() {
        return Set.of(EnhancementStatus.QA_QC_IN_PROGRESS);
    }

    @Override
    public void onTransition(Folder folder) {
        folder.setEnhancementStatus(EnhancementStatus.IMAGES_FINALIZED);
    }
} 