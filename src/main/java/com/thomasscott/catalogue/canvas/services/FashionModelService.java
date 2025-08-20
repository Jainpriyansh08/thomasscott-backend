package com.thomasscott.catalogue.canvas.services;

import com.thomasscott.catalogue.canvas.entities.FashionModel;
import com.thomasscott.catalogue.core.dtos.response.PaginatedFashionModelResponse;

import java.util.List;

public interface FashionModelService {
    /**
     * Retrieves a fashion model by its ID, or throws if not found
     * @param fashionModelId the fashion model ID
     * @return the fashion model if found
     * @throws IllegalArgumentException if not found
     */
    FashionModel findById(String fashionModelId);

    /**
     * Returns a paginated response DTO for fashion models
     */
    PaginatedFashionModelResponse getPaginatedModels(int page, int size);

    /**
     * Returns all distinct model tags
     */
    List<String> getAllDistinctTags();

    PaginatedFashionModelResponse getPaginatedModelsByTags(List<String> tags, int page, int size);
} 