package com.thomasscott.catalogue.core.specifications;

import com.thomasscott.catalogue.core.dtos.request.FolderFilterDTO;
import com.thomasscott.catalogue.core.entities.Folder;
import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;

public class FolderSpecification {
    public static Specification<Folder> withFilters(FolderFilterDTO filter) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (filter.getName() != null && !filter.getName().isEmpty()) {
                predicates.add(cb.like(cb.lower(root.get("name")), "%" + filter.getName().toLowerCase() + "%"));
            }
            if (filter.getStatus() != null) {
                predicates.add(cb.equal(root.get("enhancementStatus"), filter.getStatus()));
            }
            if (filter.getAssignedTo() != null && !filter.getAssignedTo().isEmpty()) {
                predicates.add(root.get("assignedTo").in(filter.getAssignedTo()));
            }
            if (filter.getStartDate() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), filter.getStartDate()));
            }
            if (filter.getEndDate() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), filter.getEndDate()));
            }
            if (filter.getFolderIds() != null && !filter.getFolderIds().isEmpty()) {
                predicates.add(root.get("folderId").in(filter.getFolderIds()));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
} 