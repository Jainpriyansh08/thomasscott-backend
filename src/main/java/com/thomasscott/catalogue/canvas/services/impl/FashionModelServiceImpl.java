package com.thomasscott.catalogue.canvas.services.impl;

import com.thomasscott.catalogue.canvas.entities.FashionModel;
import com.thomasscott.catalogue.canvas.mappers.FashionModelMapper;
import com.thomasscott.catalogue.canvas.repositories.FashionModelRepository;
import com.thomasscott.catalogue.canvas.services.FashionModelService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.thomasscott.catalogue.core.dtos.response.PaginatedFashionModelResponse;
import com.thomasscott.catalogue.core.dtos.response.PaginationMetadata;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Page;
import java.util.stream.Collectors;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class FashionModelServiceImpl implements FashionModelService {
    private final FashionModelRepository fashionModelRepository;
    private final FashionModelMapper fashionModelMapper;

    @Override
    public FashionModel findById(String fashionModelId) {
        log.debug("Finding fashion model by id: {}", fashionModelId);
        return fashionModelRepository.findById(fashionModelId)
                .orElseThrow(() -> new IllegalArgumentException("Fashion model not found with id: " + fashionModelId));
    }

    @Override
    public PaginatedFashionModelResponse getPaginatedModels(int page, int size) {
        Page<FashionModel> modelPage = fashionModelRepository.findAll(PageRequest.of(page, size));
        return PaginatedFashionModelResponse.builder()
                .models(modelPage.getContent().stream().map(fashionModelMapper::toDTO).collect(Collectors.toList()))
                .pagination(PaginationMetadata.builder()
                        .page(modelPage.getNumber())
                        .size(modelPage.getSize())
                        .totalElements(modelPage.getTotalElements())
                        .totalPages(modelPage.getTotalPages())
                        .hasNext(modelPage.hasNext())
                        .hasPrevious(modelPage.hasPrevious())
                        .build())
                .build();
    }

    @Override
    public List<String> getAllDistinctTags() {
        return fashionModelRepository.findDistinctTags();
    }

    @Override
    public PaginatedFashionModelResponse getPaginatedModelsByTags(List<String> tags, int page, int size) {
        Page<FashionModel> modelPage = fashionModelRepository.findByTagsIn(tags, PageRequest.of(page, size));
        return PaginatedFashionModelResponse.builder()
                .models(modelPage.getContent().stream().map(fashionModelMapper::toDTO).collect(Collectors.toList()))
                .pagination(PaginationMetadata.builder()
                        .page(modelPage.getNumber())
                        .size(modelPage.getSize())
                        .totalElements(modelPage.getTotalElements())
                        .totalPages(modelPage.getTotalPages())
                        .hasNext(modelPage.hasNext())
                        .hasPrevious(modelPage.hasPrevious())
                        .build())
                .build();
    }
} 