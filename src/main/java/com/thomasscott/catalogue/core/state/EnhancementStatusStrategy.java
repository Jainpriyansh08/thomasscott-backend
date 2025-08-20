package com.thomasscott.catalogue.core.state;

import com.thomasscott.catalogue.core.entities.Folder;
import com.thomasscott.catalogue.core.entities.Folder.EnhancementStatus;
import java.util.Set;

public interface EnhancementStatusStrategy {
    /**
     * Get the current status this strategy handles
     * @return the enhancement status
     */
    EnhancementStatus getStatus();

    /**
     * Get the allowed next statuses from the current status
     * @return set of allowed next statuses
     */
    Set<EnhancementStatus> getAllowedNextStatuses();

    /**
     * Execute any actions required when transitioning to this status
     * @param folder the folder being processed
     */
    void onTransition(Folder folder);
} 