package com.thomasscott.catalogue.canvas.services.impl;

import com.thomasscott.catalogue.canvas.dtos.proxy.WeshopCreateTaskRequest;
import com.thomasscott.catalogue.canvas.dtos.proxy.WeshopCreateTaskResponse;
import com.thomasscott.catalogue.canvas.dtos.proxy.WeshopExecuteTaskRequest;
import com.thomasscott.catalogue.canvas.dtos.proxy.WeshopExecuteTaskResponse;
import com.thomasscott.catalogue.canvas.services.WeshopService;
import com.thomasscott.catalogue.client.WeshopFeignClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.core.io.Resource;
import com.thomasscott.catalogue.canvas.dtos.proxy.WeshopImageUploadResponse;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
@Slf4j
public class WeshopServiceImpl implements WeshopService {
    private final WeshopFeignClient weshopFeignClient;

    @Override
    public WeshopCreateTaskResponse createTask(WeshopCreateTaskRequest request) {
        log.info("Calling Weshop createTask with request: {}", request);
        // mock this for now
        WeshopCreateTaskResponse response = weshopFeignClient.createTask(request);
        if (response == null || !response.isSuccess()) {
            log.error("Weshop createTask failed. Request: {}, Response: {}", request, response);
            throw new RuntimeException("Weshop createTask failed: " + (response != null ? response.getMessage() : "null response"));
        }
        log.info("Weshop createTask succeeded. TaskId: {}", response.getData() != null ? response.getData().getTaskId() : null);
        return response;
    }

    @Override
    public WeshopExecuteTaskResponse executeTask(WeshopExecuteTaskRequest request) {
        log.info("Calling Weshop executeTask with request: {}", request);
        // mock this for now
         WeshopExecuteTaskResponse response = weshopFeignClient.executeTask(request);
        if (response == null || !response.isSuccess()) {
            log.error("Weshop executeTask failed. Request: {}, Response: {}", request, response);
            throw new RuntimeException("Weshop executeTask failed: " + (response != null ? response.getMessage() : "null response"));
        }
        log.info("Weshop executeTask succeeded. ExecutionId: {}", response.getData() != null ? response.getData().getExecutionId() : null);
        return response;
    }

    @Override
    public String uploadImage(MultipartFile image) {
        log.info("Uploading image to Weshop resource library: {}", image.getOriginalFilename());
        WeshopImageUploadResponse response = weshopFeignClient.uploadImage(image);
        if (response == null || !response.isSuccess() || response.getData() == null || response.getData().getImage() == null) {
            throw new RuntimeException("Weshop image upload failed: " + (response != null ? response.getMsg() : "null response"));
        }
        log.info("Weshop image upload response: success={}, code={}, msg={}", response.isSuccess(), response.getCode(), response.getMsg());
        return response.getData().getImage();
    }
} 