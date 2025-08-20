package com.thomasscott.catalogue.canvas.repositories;

import com.thomasscott.catalogue.canvas.entities.CanvasJob;
import com.thomasscott.catalogue.core.repositories.TenantAwareRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface CanvasJobRepository extends TenantAwareRepository<CanvasJob, String> {
    Optional<CanvasJob> findByExecutionId(String executionId);
    List<CanvasJob> findAllByFolder_FolderId(String folderId);
    List<CanvasJob> findAllByFolder_FolderIdIn(Set<String> folderIds);
    List<CanvasJob> findAllByImage_ImageIdIn(Set<String> imageIds);
    boolean existsByFolder_FolderId(String folderId);
    boolean existsByImage_ImageId(String imageId);
    Optional<CanvasJob> findTopByImage_ImageIdOrderByCreatedAtDesc(String imageId);
} 