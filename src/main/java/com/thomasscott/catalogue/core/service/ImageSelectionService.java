package com.thomasscott.catalogue.core.service;

import java.util.List;

public interface ImageSelectionService {
    void selectImagesForListing(List<String> imageIds, List<Long> canvasImageIds);
    void deselectImagesForListing(List<String> imageIds);
} 