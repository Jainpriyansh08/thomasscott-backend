package com.thomasscott.catalogue.canvas.services;

import com.thomasscott.catalogue.canvas.dtos.proxy.WeshopCreateTaskRequest;
import com.thomasscott.catalogue.canvas.dtos.proxy.WeshopCreateTaskResponse;
import com.thomasscott.catalogue.canvas.dtos.proxy.WeshopExecuteTaskRequest;
import com.thomasscott.catalogue.canvas.dtos.proxy.WeshopExecuteTaskResponse;
import org.springframework.web.multipart.MultipartFile;

public interface WeshopService {
    WeshopCreateTaskResponse createTask(WeshopCreateTaskRequest request);
    WeshopExecuteTaskResponse executeTask(WeshopExecuteTaskRequest request);
    String uploadImage(MultipartFile image);
} 