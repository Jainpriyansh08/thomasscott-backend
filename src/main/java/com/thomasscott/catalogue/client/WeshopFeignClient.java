package com.thomasscott.catalogue.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import com.thomasscott.catalogue.canvas.dtos.proxy.WeshopCreateTaskRequest;
import com.thomasscott.catalogue.canvas.dtos.proxy.WeshopCreateTaskResponse;
import com.thomasscott.catalogue.canvas.dtos.proxy.WeshopExecuteTaskRequest;
import com.thomasscott.catalogue.canvas.dtos.proxy.WeshopExecuteTaskResponse;
import com.thomasscott.catalogue.canvas.dtos.proxy.WeshopImageUploadResponse;
    
@FeignClient(name = "weshopClient", url = "${weshop.api.url}", configuration = WeshopFeignConfig.class)
public interface WeshopFeignClient {
    @PostMapping("/agent/task/create")
    WeshopCreateTaskResponse createTask(@RequestBody WeshopCreateTaskRequest request);

    @PostMapping("/agent/task/execute")
    WeshopExecuteTaskResponse executeTask(@RequestBody WeshopExecuteTaskRequest request);

    @PostMapping(value = "/asset/upload/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    WeshopImageUploadResponse uploadImage(@RequestPart("image") MultipartFile image);
} 