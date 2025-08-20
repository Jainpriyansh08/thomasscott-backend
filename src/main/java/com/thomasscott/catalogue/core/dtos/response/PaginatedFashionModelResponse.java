package com.thomasscott.catalogue.core.dtos.response;

import com.thomasscott.catalogue.canvas.dtos.FashionModelDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaginatedFashionModelResponse {
    private List<FashionModelDTO> models;
    private PaginationMetadata pagination;
} 