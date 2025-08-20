package com.thomasscott.catalogue.canvas.services;

import com.thomasscott.catalogue.canvas.entities.Location;
import com.thomasscott.catalogue.core.dtos.response.PaginatedLocationResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface LocationService {
    /**
     * Retrieves a location by its ID, or throws if not found
     * @param locationId the location ID
     * @return the location if found
     * @throws IllegalArgumentException if not found
     */
    Location findById(String locationId);

    /**
     * Returns a paginated list of locations
     */
    Page<Location> findAll(Pageable pageable);

    /**
     * Returns a paginated response DTO for locations
     */
    PaginatedLocationResponse getPaginatedLocations(int page, int size);

    /**
     * Returns a paginated response DTO for locations filtered by tags
     */
    PaginatedLocationResponse getPaginatedLocationsByTags(List<String> tags, int page, int size);

    /**
     * Returns all distinct location tags
     */
    List<String> getAllDistinctTags();
} 