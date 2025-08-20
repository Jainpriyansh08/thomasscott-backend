package com.thomasscott.catalogue.core.dtos.request;

import jakarta.validation.constraints.NotNull;

public record UploadImagesRequest(
    @NotNull(message = "Upload session ID is required")
    String uploadSessionId
) {} 