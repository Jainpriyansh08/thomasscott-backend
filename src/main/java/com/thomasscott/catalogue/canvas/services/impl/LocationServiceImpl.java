package com.thomasscott.catalogue.canvas.services.impl;

import com.thomasscott.catalogue.canvas.entities.Location;
import com.thomasscott.catalogue.canvas.mappers.LocationMapper;
import com.thomasscott.catalogue.canvas.repositories.LocationRepository;
import com.thomasscott.catalogue.canvas.services.LocationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.thomasscott.catalogue.core.dtos.response.PaginatedLocationResponse;
import com.thomasscott.catalogue.core.dtos.response.PaginationMetadata;
import java.util.stream.Collectors;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class LocationServiceImpl implements LocationService {
    private final LocationRepository locationRepository;
    private final LocationMapper locationMapper;

    @Override
    public Location findById(String locationId) {
        log.debug("Finding location by id: {}", locationId);
        return locationRepository.findById(locationId)
                .orElseThrow(() -> new IllegalArgumentException("Location not found with id: " + locationId));
    }

    @Override
    public Page<Location> findAll(Pageable pageable) {
        return locationRepository.findAll(pageable);
    }

    @Override
    public PaginatedLocationResponse getPaginatedLocations(int page, int size) {
        Page<Location> locationPage = locationRepository.findAll(PageRequest.of(page, size));
        return PaginatedLocationResponse.builder()
                .locations(locationPage.getContent().stream().map(locationMapper::toDTO).collect(Collectors.toList()))
                .pagination(PaginationMetadata.builder()
                        .page(locationPage.getNumber())
                        .size(locationPage.getSize())
                        .totalElements(locationPage.getTotalElements())
                        .totalPages(locationPage.getTotalPages())
                        .hasNext(locationPage.hasNext())
                        .hasPrevious(locationPage.hasPrevious())
                        .build())
                .build();
    }

    @Override
    public List<String> getAllDistinctTags() {
        List<String> tags = locationRepository.findDistinctTags();
        log.info("All distinct tags in database: {}", tags);
        return tags;
    }

    @Override
    public PaginatedLocationResponse getPaginatedLocationsByTags(List<String> tags, int page, int size) {
        log.info("Filtering locations by tags: {}", tags);
        long totalCount = locationRepository.countByTagsIn(tags);
        log.info("Total count for tags {}: {}", tags, totalCount);
        Page<Location> locationPage = locationRepository.findByTagsIn(tags, PageRequest.of(page, size));
        log.info("Found {} locations out of {} total", locationPage.getContent().size(), locationPage.getTotalElements());
        return PaginatedLocationResponse.builder()
                .locations(locationPage.getContent().stream().map(locationMapper::toDTO).collect(Collectors.toList()))
                .pagination(PaginationMetadata.builder()
                        .page(locationPage.getNumber())
                        .size(locationPage.getSize())
                        .totalElements(locationPage.getTotalElements())
                        .totalPages(locationPage.getTotalPages())
                        .hasNext(locationPage.hasNext())
                        .hasPrevious(locationPage.hasPrevious())
                        .build())
                .build();
    }
} 