package com.thomasscott.catalogue.canvas.dtos;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.util.Set;

@ValidCanvasJobInitiateRequest
@Data
public class CanvasJobInitiateRequest {
    @NotNull(message = "Image IDs are required")
    private Set<String> imageIds;
    private String locationId;
    private String fashionModelId;
    private String themeId; // optional
}