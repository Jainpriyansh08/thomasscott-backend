package com.thomasscott.catalogue.canvas.services.impl;

import com.thomasscott.catalogue.canvas.entities.CanvasJobImage;
import com.thomasscott.catalogue.canvas.repositories.CanvasJobImageRepository;
import com.thomasscott.catalogue.canvas.services.CanvasJobImageService;

import jakarta.persistence.EntityNotFoundException;

import com.thomasscott.catalogue.canvas.dtos.CanvasJobImageDto;
import com.thomasscott.catalogue.canvas.mappers.CanvasJobImageMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;
import java.util.List;


@Service
@Slf4j
@RequiredArgsConstructor
public class CanvasJobImageServiceImpl implements CanvasJobImageService {
    private final CanvasJobImageRepository canvasJobImageRepository;
    private final CanvasJobImageMapper canvasJobImageMapper;

    @Override
    public void save(CanvasJobImageDto dto) {
        log.debug("Saving canvas job image DTO: {}", dto);
        CanvasJobImage entity = canvasJobImageMapper.toEntity(dto);
        canvasJobImageRepository.save(entity);
        log.debug("Canvas job image entity saved: {}", entity);
    }

    @Override
    public boolean existsByExecutionId(String executionId) {
        return canvasJobImageRepository.existsByExecutionId(executionId);
    }

    @Override
    public List<CanvasJobImage> findAllByFolderIds(List<String> folderIds) {
        return canvasJobImageRepository.findAllByFolder_FolderIdIn(folderIds);
    }

    @Override
    public void deleteById(Long id) {
        log.debug("Deleting CanvasJobImage with id: {}", id);
        // Check if the CanvasJobImage exists
        if (!canvasJobImageRepository.existsById(id)) {
            throw new EntityNotFoundException("CanvasJobImage not found with id: " + id);
        }
        canvasJobImageRepository.deleteById(id);
    }
} 