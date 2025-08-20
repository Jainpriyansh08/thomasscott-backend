package com.thomasscott.catalogue.canvas.dtos.proxy;

import lombok.Data;
import lombok.Builder;

@Data
@Builder
public class WeshopExecuteTaskRequest {
    private String taskId;
    private ExecutionParams params;
    private String callbackUrl; // optional
} 