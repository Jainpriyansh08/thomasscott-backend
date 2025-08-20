package com.thomasscott.catalogue.canvas.dtos.proxy;

import lombok.Data;

@Data
public class WeshopCreateTaskResponse {
    private boolean success;
    private int code;
    private String message;
    private CreateTaskData data;
} 