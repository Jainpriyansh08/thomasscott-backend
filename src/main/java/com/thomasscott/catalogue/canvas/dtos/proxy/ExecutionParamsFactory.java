package com.thomasscott.catalogue.canvas.dtos.proxy;

import com.thomasscott.catalogue.canvas.dtos.enums.Pose;
import com.thomasscott.catalogue.canvas.dtos.enums.GeneratedContent;
import com.thomasscott.catalogue.canvas.dtos.enums.MaskType;
import com.thomasscott.catalogue.canvas.dtos.CanvasJobInitiateRequest;

public class ExecutionParamsFactory {
    public static ExecutionParams create(CanvasJobInitiateRequest request) {
        ExecutionParams.ExecutionParamsBuilder builder = ExecutionParams.builder();
        builder.resizeToOriginalImage(true);
        if (request.getThemeId() != null || (request.getLocationId() != null && !request.getLocationId().isBlank() && request.getFashionModelId() != null && !request.getFashionModelId().isBlank())) {
            builder.pose(Pose.ORIGINAL_IMAGE_POSE)
                   .generatedContent(GeneratedContent.FREE_CREATION)
                   .maskType(MaskType.AUTO_APPAREL_SEGMENT)
                   .locationId(Long.parseLong(request.getLocationId()))
                   .fashionModelId(Long.parseLong(request.getFashionModelId()));
        } else if (request.getLocationId() != null && !request.getLocationId().isBlank()) {
            builder.pose(Pose.ORIGINAL_IMAGE_POSE)
                   .generatedContent(GeneratedContent.FREE_CREATION)
                   .maskType(MaskType.AUTO_SUBJECT_SEGMENT)
                   .locationId(Long.parseLong(request.getLocationId()));
        } else if (request.getFashionModelId() != null && !request.getFashionModelId().isBlank()) {
            builder.pose(Pose.ORIGINAL_IMAGE_POSE)
                   .generatedContent(GeneratedContent.REFER_TO_ORIGIN)
                   .maskType(MaskType.AUTO_HUMAN_SEGMENT)
                   .fashionModelId(Long.parseLong(request.getFashionModelId()));
        }
        return builder.build();
    }
} 