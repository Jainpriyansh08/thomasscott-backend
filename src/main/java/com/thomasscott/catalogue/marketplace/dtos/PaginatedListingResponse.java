package com.thomasscott.catalogue.marketplace.dtos;

import com.thomasscott.catalogue.core.dtos.response.PaginationMetadata;
import lombok.Builder;
import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaginatedListingResponse {
    private List<ListingResponseDTO> content;
    private PaginationMetadata metadata;
} 