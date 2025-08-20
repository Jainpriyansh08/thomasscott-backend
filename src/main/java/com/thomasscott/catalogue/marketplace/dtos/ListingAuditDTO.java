package com.thomasscott.catalogue.marketplace.dtos;

import com.thomasscott.catalogue.marketplace.entities.ListingAudit;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ListingAuditDTO {
    private Long id;
    private String listingId;
    private String listingName;
    private ListingAudit.ListingAuditStatus oldStatus;
    private ListingAudit.ListingAuditStatus newStatus;
    private Instant changedAt;
    private UserDTO assignedTo;
    private UserDTO assignedBy;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserDTO {
        private String userId;
        private String name;
    }
} 