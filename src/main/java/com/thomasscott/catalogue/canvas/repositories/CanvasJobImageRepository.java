package com.thomasscott.catalogue.canvas.repositories;

import com.thomasscott.catalogue.canvas.entities.CanvasJobImage;
import com.thomasscott.catalogue.core.repositories.TenantAwareRepository;

import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CanvasJobImageRepository extends TenantAwareRepository<CanvasJobImage, Long> {
    // Add custom queries if needed
    boolean existsByExecutionId(String executionId);

    List<CanvasJobImage> findAllByFolder_FolderIdIn(List<String> folderIds);
} 