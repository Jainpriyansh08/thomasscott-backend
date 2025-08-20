package com.thomasscott.catalogue.canvas.services;

import com.thomasscott.catalogue.canvas.entities.CanvasJob;

import java.util.List;
import java.util.Set;

public interface CanvasJobService {
    // Define CRUD methods for CanvasJob entity here
    void save(CanvasJob canvasJob);
    CanvasJob findByExecutionId(String executionId);
    List<CanvasJob> findAllByFolderId(String folderId);
    List<CanvasJob> findAllByFolderIds(Set<String> folderIds);
    List<CanvasJob> findAllByImageIds(Set<String> imageIds);
    boolean existsByFolderId(String folderId);
    boolean existsByImageId(String imageId);
    CanvasJob findByJobId(String jobId);
    CanvasJob findAnyByImageId(String imageId);
} 