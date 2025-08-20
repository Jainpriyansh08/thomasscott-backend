package com.thomasscott.catalogue.controllers;

import com.thomasscott.catalogue.canvas.services.LocationService;
import com.thomasscott.catalogue.canvas.services.FashionModelService;
import com.thomasscott.catalogue.core.enums.Article;
import com.thomasscott.catalogue.core.enums.Brand;
import com.thomasscott.catalogue.core.enums.Gender;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.validation.annotation.Validated;
import com.thomasscott.catalogue.core.dtos.response.PaginatedLocationResponse;
import com.thomasscott.catalogue.core.dtos.response.PaginatedFashionModelResponse;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.ArrayList;


@RestController
@RequestMapping("/api/v1/info")
@RequiredArgsConstructor
@Validated
@Slf4j
public class InfoController {
    private final LocationService locationService;
    private final FashionModelService fashionModelService;

    @GetMapping("/locations")
    @Operation(summary = "Get paginated locations", description = "Returns a paginated list of locations with page size 9. Optionally filter by tags using ?tags=tag1&tags=tag2.")
    public ResponseEntity<PaginatedLocationResponse> getLocations(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(required = false) List<String> tags) {
        log.info("Received tags parameter: {}", tags);
        
        if (tags != null && !tags.isEmpty()) {
            return ResponseEntity.ok(locationService.getPaginatedLocationsByTags(tags, page, 9));
        } else {
            return ResponseEntity.ok(locationService.getPaginatedLocations(page, 9));
        }
    }

    @GetMapping("/models")
    @Operation(summary = "Get paginated models", description = "Returns a paginated list of models with page size 9. Optionally filter by tags using ?tags=tag1&tags=tag2.")
    public ResponseEntity<PaginatedFashionModelResponse> getModels(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(required = false) List<String> tags) {
        if (tags != null && !tags.isEmpty()) {
            return ResponseEntity.ok(fashionModelService.getPaginatedModelsByTags(tags, page, 9));
        } else {
            return ResponseEntity.ok(fashionModelService.getPaginatedModels(page, 9));
        }
    }

    @GetMapping("/metadata")
    @Operation(summary = "Get unique brands, articles and genders", description = "Returns all unique brands, articles and genders from their respective enums.")
    public ResponseEntity<Map<String, List<String>>> getEnums() {
        List<String> brands = Arrays.stream(Brand.values())
                .map(Brand::getLabel)
                .collect(Collectors.toList());
        
        List<String> articles = Arrays.stream(Article.values())
                .map(Article::getLabel)
                .collect(Collectors.toList());
        
        List<String> genders = Arrays.stream(Gender.values())
                .map(Gender::getLabel)
                .collect(Collectors.toList());
        
        Map<String, List<String>> response = Map.of(
                "brands", brands,
                "articles", articles,
                "genders", genders
        );
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/locations/tags")
    @Operation(summary = "Get all distinct location tags", description = "Returns all unique tags used for locations.")
    public ResponseEntity<List<String>> getLocationTags() {
        return ResponseEntity.ok(locationService.getAllDistinctTags());
    }

    @GetMapping("/models/tags")
    @Operation(summary = "Get all distinct model tags", description = "Returns all unique tags used for fashion models.")
    public ResponseEntity<List<String>> getModelTags() {
        return ResponseEntity.ok(fashionModelService.getAllDistinctTags());
    }
}
