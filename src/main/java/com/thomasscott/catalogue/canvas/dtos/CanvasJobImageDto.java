package com.thomasscott.catalogue.canvas.dtos;

import lombok.Data;

@Data
public class CanvasJobImageDto {
    private Long id;
    private String jobId;
    private String imageId;
    private String folderId;
    private String imageUrl;
    private String executionId;
    private String status;
} 