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
public class LocationDTO {
    private String locationId;
    private String name;
    private String imageUrl;
    private List<String> tags;
} 