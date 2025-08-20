package com.thomasscott.catalogue.canvas.dtos.proxy;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class WeshopExecuteTaskResponse {
    private boolean success;
    private int code;
    private String message;
    private ExecuteTaskData data;

    @Data
    public static class ExecuteTaskData {
        private String executionId;
    }
} 