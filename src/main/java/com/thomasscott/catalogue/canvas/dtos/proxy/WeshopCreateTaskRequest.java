package com.thomasscott.catalogue.canvas.dtos.proxy;

import lombok.Data;
import lombok.Builder;
@Data
@Builder
public class WeshopCreateTaskRequest {
    private String agentName;
    private String agentVersion;
    private InitParams initParams;

    @Data
    @Builder
    public static class InitParams {
        private String taskName;
        private String originalImage;
    }
} 