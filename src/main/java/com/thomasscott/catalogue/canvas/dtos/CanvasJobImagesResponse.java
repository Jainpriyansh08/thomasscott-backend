package com.thomasscott.catalogue.canvas.dtos;

import lombok.Data;
import lombok.Builder;
import java.util.List;

@Data
@Builder
public class CanvasJobImagesResponse {
    private List<FolderGroup> folders;

    @Data
    @Builder
    public static class FolderGroup {
        private String folderId;
        private String folderName;
        private List<OriginalImageGroup> images;
    }

    @Data
    @Builder
    public static class OriginalImageGroup {
        private String originalImageId;
        private String originalImageUrl;
        private List<GeneratedImage> generated;
        private Status jobStatus;
    }

    @Data
    @Builder
    public static class GeneratedImage {
        private Long canvasJobImageId;
        private String url;
        private String status;
        private String createdAt;
    }

    public enum Status {
        NOT_STARTED,
        IN_PROGRESS,
        SUCCESS
    }
} 