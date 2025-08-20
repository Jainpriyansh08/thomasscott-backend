package com.thomasscott.catalogue.canvas.services;

import java.util.List;


import com.thomasscott.catalogue.canvas.dtos.CanvasJobImageDto;
import com.thomasscott.catalogue.canvas.entities.CanvasJobImage;

/**
 * Service interface for managing CanvasJobImage entities.
 * <p>
 * This interface provides methods for saving and checking the existence of
 * CanvasJobImage entities based on their execution ID.
 */
public interface CanvasJobImageService {
    void save(CanvasJobImageDto dto);
    boolean existsByExecutionId(String executionId);
    List<CanvasJobImage> findAllByFolderIds(List<String> folderIds);
    void deleteById(Long id);
}