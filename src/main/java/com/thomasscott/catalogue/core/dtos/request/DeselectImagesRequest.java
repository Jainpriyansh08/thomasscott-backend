package com.thomasscott.catalogue.core.dtos.request;

import java.util.List;
import jakarta.validation.constraints.NotEmpty;

public record DeselectImagesRequest(
    @NotEmpty(message = "imageIds must not be empty") List<String> imageIds
) {} 