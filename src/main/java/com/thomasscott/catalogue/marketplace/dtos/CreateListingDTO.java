package com.thomasscott.catalogue.marketplace.dtos;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateListingDTO {
    @NotNull(message = "Folder ID is required")
    private String folderId;
    @NotNull(message = "Tenant ID is required")
    private String tenantId;
    @NotNull(message = "Marketplace ID is required")
    private String marketplaceId;
} 