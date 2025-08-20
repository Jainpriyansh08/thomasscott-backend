package com.thomasscott.catalogue.canvas.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.util.List;

@Data
@AllArgsConstructor
public class CanvasJobInitiateResponse {
    private List<JobResult> results;

    @Data
    @AllArgsConstructor
    public static class JobResult {
        private String jobId;
        private String taskId;
        private String executionId;
    }
} 