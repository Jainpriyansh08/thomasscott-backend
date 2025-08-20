package com.thomasscott.catalogue.canvas.dtos.proxy;

import lombok.Data;
import lombok.Builder;
import com.thomasscott.catalogue.canvas.dtos.enums.Pose;
import com.thomasscott.catalogue.canvas.dtos.enums.GeneratedContent;
import com.thomasscott.catalogue.canvas.dtos.enums.MaskType;

@Data
@Builder
public class ExecutionParams {
    private Pose pose;
    private GeneratedContent generatedContent;
    private MaskType maskType;
    private Long locationId;
    private Long fashionModelId;
    private boolean resizeToOriginalImage;
} 