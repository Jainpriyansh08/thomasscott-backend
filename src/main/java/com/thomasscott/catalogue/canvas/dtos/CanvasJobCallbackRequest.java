package com.thomasscott.catalogue.canvas.dtos;

import lombok.Data;
import java.util.List;

@Data
public class CanvasJobCallbackRequest {
    private String agentVersion;
    private String agentName;
    private InitParams initParams;
    private List<Execution> executions;

    @Data
    public static class InitParams {
        private String originalImage;
        private String taskName;
    }

    @Data
    public static class Execution {
        private String executionId;
        private String executionTime;
        private String status;
        private Params params;
        private List<Result> result;
    }

    @Data
    public static class Params {
        private String generatedContent;
        private String maskType;
        private int skinTexture;
        private int oriSubRotate;
        private long locationId;
        private int batchCount;
    }

    @Data
    public static class Result {
        private String status;
        private String image;    // will be null during progress updates
        private String progress; // will be null in final results
    }
}
