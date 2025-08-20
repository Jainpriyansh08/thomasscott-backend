package com.thomasscott.catalogue.core.dtos.response;

import com.thomasscott.catalogue.canvas.dtos.LocationDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaginatedLocationResponse {
    private List<LocationDTO> locations;
    private PaginationMetadata pagination;
} 