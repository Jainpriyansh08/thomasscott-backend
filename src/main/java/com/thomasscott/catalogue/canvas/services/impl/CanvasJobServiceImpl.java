package com.thomasscott.catalogue.canvas.services.impl;

import com.thomasscott.catalogue.canvas.services.CanvasJobService;

import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import com.thomasscott.catalogue.canvas.entities.CanvasJob;
import com.thomasscott.catalogue.canvas.repositories.CanvasJobRepository;
import lombok.RequiredArgsConstructor;
import jakarta.persistence.EntityNotFoundException;

@Service
@RequiredArgsConstructor
public class CanvasJobServiceImpl implements CanvasJobService {
    private final CanvasJobRepository canvasJobRepository;

    @Override
    public void save(CanvasJob canvasJob) {
        canvasJobRepository.save(canvasJob);
    }

    @Override
    public CanvasJob findByExecutionId(String executionId) {
        return canvasJobRepository.findByExecutionId(executionId)
            .orElseThrow(() -> new EntityNotFoundException("CanvasJob not found for executionId: " + executionId));
    }

    @Override
    public List<CanvasJob> findAllByFolderId(String folderId) {
        return canvasJobRepository.findAllByFolder_FolderId(folderId);
    }

    @Override
    public List<CanvasJob> findAllByFolderIds(Set<String> folderIds) {
        return canvasJobRepository.findAllByFolder_FolderIdIn(folderIds);
    }

    @Override
    public boolean existsByFolderId(String folderId) {
        return canvasJobRepository.existsByFolder_FolderId(folderId);
    }

    @Override
    public boolean existsByImageId(String imageId) {
        return canvasJobRepository.existsByImage_ImageId(imageId);
    }

    @Override
    public List<CanvasJob> findAllByImageIds(Set<String> imageIds) {
        return canvasJobRepository.findAllByImage_ImageIdIn(imageIds);
    }

    @Override
    public CanvasJob findByJobId(String jobId) {
        return canvasJobRepository.findById(jobId)
            .orElseThrow(() -> new EntityNotFoundException("CanvasJob not found for jobId: " + jobId));
    }

    @Override
    public CanvasJob findAnyByImageId(String imageId) {
        return canvasJobRepository.findTopByImage_ImageIdOrderByCreatedAtDesc(imageId)
            .orElseThrow(() -> new EntityNotFoundException("CanvasJob not found for imageId: " + imageId));
    }
}