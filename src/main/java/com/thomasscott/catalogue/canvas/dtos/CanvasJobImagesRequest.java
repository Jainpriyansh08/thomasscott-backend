package com.thomasscott.catalogue.canvas.dtos;

import lombok.Data;
import java.util.List;

@Data
public class CanvasJobImagesRequest {
    private List<String> folderIds;
} 