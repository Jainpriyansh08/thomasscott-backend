package com.thomasscott.catalogue.core.repositories;

import com.thomasscott.catalogue.core.entities.Image;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Modifying;

@Repository
public interface ImageRepository extends TenantAwareRepository<Image, String> {

    @Query("SELECT i FROM Image i WHERE i.folderId IN :folderIds order by i.createdAt asc")
    List<Image> findImagesByFolderIds(@Param("folderIds") List<String> folderIds);

    @Modifying
    @Query("UPDATE Image i SET i.selectedForListing = true WHERE i.imageId IN :ids")
    void markSelectedForListing(@Param("ids") List<String> ids);

    @Modifying
    @Query("UPDATE Image i SET i.selectedForListing = false WHERE i.imageId IN :ids")
    void markDeselectedForListing(@Param("ids") List<String> ids);

    List<Image> findByCanvasJobImageIdAndSelectedForListing(Long canvasJobImageId, Boolean selectedForListing);

    List<Image> findByFolderIdAndSelectedForListingTrueOrderByCreatedAtAsc(String folderId);
} 