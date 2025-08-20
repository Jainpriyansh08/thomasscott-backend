package com.thomasscott.catalogue.marketplace.dtos;

import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ListingAssignmentRequest {
    @NotEmpty(message = "Listing IDs cannot be empty")
    private List<String> listingIds;
    @NotBlank(message = "User ID cannot be blank")
    private String userId;
} 