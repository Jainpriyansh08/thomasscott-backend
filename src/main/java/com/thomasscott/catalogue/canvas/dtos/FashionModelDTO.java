package com.thomasscott.catalogue.canvas.dtos;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FashionModelDTO {
    private String fashionModelId;
    private String name;
    private String imageUrl;
    private Object profile;
    private List<String> tags;
    private String type;
} 