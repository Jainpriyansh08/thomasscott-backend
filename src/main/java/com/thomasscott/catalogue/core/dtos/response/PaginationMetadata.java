package com.thomasscott.catalogue.core.dtos.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PaginationMetadata {
    private int page;
    private int size;
    private long totalElements;
    private int totalPages;
    private boolean hasNext;
    private boolean hasPrevious;
} 