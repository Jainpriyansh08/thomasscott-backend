package com.thomasscott.catalogue.marketplace.specifications;

import com.thomasscott.catalogue.marketplace.dtos.ListingFilterDTO;
import com.thomasscott.catalogue.marketplace.entities.Listing;
import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import com.thomasscott.catalogue.config.TenantContext;

public class ListingSpecification {
    public static Specification<Listing> withFilters(ListingFilterDTO filter) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            
            // Add tenant filtering - this is critical for security
            Long tenantId = TenantContext.getCurrentTenantAsLong();
            if (tenantId != null) {
                predicates.add(cb.equal(root.get("tenantId"), tenantId));
            }
            
            if (filter.getStartDate() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), filter.getStartDate()));
            }
            if (filter.getEndDate() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), filter.getEndDate()));
            }
            if (filter.getAssignedTo() != null) {
                predicates.add(cb.equal(root.get("assignedTo").get("userId"), filter.getAssignedTo()));
            }
            if (filter.getStatus() != null) {
                predicates.add(cb.equal(root.get("status"), filter.getStatus()));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
} 