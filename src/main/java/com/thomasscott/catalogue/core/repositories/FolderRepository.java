package com.thomasscott.catalogue.core.repositories;

import com.thomasscott.catalogue.core.entities.Folder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FolderRepository extends TenantAwareRepository<Folder, String> {
    Optional<Folder> findByUploadSessionId(String uploadSessionId);
    Page<Folder> findAllByAssignedTo(String assignedTo, Pageable pageable);
    long countByFolderIdIn(List<String> folderIds);
} 