package com.thomasscott.catalogue.canvas.dtos.proxy;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class WeshopImageUploadResponse {
    private boolean success;
    private String code;
    private String msg;
    private ImageData data;

    @lombok.Data
    public static class ImageData {
        private String image;
    }
} 