package com.thomasscott.catalogue.controllers;

import com.thomasscott.catalogue.core.dtos.request.SelectImagesRequest;
import com.thomasscott.catalogue.core.dtos.request.DeselectImagesRequest;
import com.thomasscott.catalogue.core.service.ImageSelectionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class ImageSelectionController {

    private final ImageSelectionService imageSelectionService;

    @PostMapping("/select")
    public ResponseEntity<Void> selectImages(@RequestBody @Valid SelectImagesRequest request) {
        imageSelectionService.selectImagesForListing(request.imageIds(), request.canvasImageIds());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/deselect")
    public ResponseEntity<Void> deselectImages(@RequestBody @Valid DeselectImagesRequest request) {
        imageSelectionService.deselectImagesForListing(request.imageIds());
        return ResponseEntity.noContent().build();
    }
} 