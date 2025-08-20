package com.thomasscott.catalogue.core.state.strategies;

import com.thomasscott.catalogue.core.entities.Folder;
import com.thomasscott.catalogue.core.entities.Folder.EnhancementStatus;
import com.thomasscott.catalogue.core.state.EnhancementStatusStrategy;
import java.util.Set;

public class QaQcInProgressEnhancementStrategy implements EnhancementStatusStrategy {
    @Override
    public EnhancementStatus getStatus() {
        return EnhancementStatus.QA_QC_IN_PROGRESS;
    }

    @Override
    public Set<EnhancementStatus> getAllowedNextStatuses() {
        return Set.of(EnhancementStatus.READY_FOR_LISTING);
    }

    @Override
    public void onTransition(Folder folder) {
        folder.setEnhancementStatus(EnhancementStatus.QA_QC_IN_PROGRESS);
        String assignedBy = folder.getAssignedBy();
        String assignedTo = folder.getAssignedTo();
        folder.setAssignedBy(assignedTo);
        folder.setAssignedTo(assignedBy);
    }
} 