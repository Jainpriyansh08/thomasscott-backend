package com.thomasscott.catalogue.core.dtos.request;

import com.thomasscott.catalogue.core.validation.AtLeastOneNotEmpty;
import java.util.List;

@AtLeastOneNotEmpty
public record SelectImagesRequest(
    List<Long> canvasImageIds,
    List<String> imageIds
) {} 