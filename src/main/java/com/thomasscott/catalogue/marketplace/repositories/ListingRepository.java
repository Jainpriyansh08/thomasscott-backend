package com.thomasscott.catalogue.marketplace.repositories;

import com.thomasscott.catalogue.marketplace.dtos.ListingWithDetailsProjection;
import com.thomasscott.catalogue.marketplace.entities.Listing;
import com.thomasscott.catalogue.core.repositories.TenantAwareRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ListingRepository extends TenantAwareRepository<Listing, String> {
    // Additional query methods can be added here later for filtering
    List<Listing> findAllByFolder_FolderId(String folderId);

    @Query("""
        SELECT l FROM Listing l
        LEFT JOIN l.marketplace m
        LEFT JOIN l.assignedTo u
        LEFT JOIN l.folder f
        WHERE l.tenantId = :tenantId
        ORDER BY l.folder.folderId
    """)
    Page<ListingWithDetailsProjection> findAllWithDetails(@Param("tenantId") Long tenantId, Pageable pageable);

    @Query("""
        SELECT l FROM Listing l
        LEFT JOIN l.marketplace m
        LEFT JOIN l.assignedTo u
        LEFT JOIN l.folder f
        WHERE u.userId = :userId
        AND l.tenantId = :tenantId
        ORDER BY l.folder.folderId
    """)
    Page<ListingWithDetailsProjection> findAllWithDetailsByAssignedTo(@Param("userId") String userId, @Param("tenantId") Long tenantId, Pageable pageable);

    // New method for bulk update functionality
    @Query("""
        SELECT l FROM Listing l 
        JOIN l.folder f 
        JOIN l.marketplace m 
        WHERE f.name = :folderName 
        AND m.name = :marketplaceName 
        AND l.tenantId = :#{T(com.thomasscott.catalogue.config.TenantContext).getCurrentTenantAsLong()}
        """)
    Optional<Listing> findByFolderNameAndMarketplaceName(
        @Param("folderName") String folderName, 
        @Param("marketplaceName") String marketplaceName
    );
} 