package com.thomasscott.catalogue.core.repositories;

import org.springframework.stereotype.Repository;
import com.thomasscott.catalogue.core.entities.UploadSession;

@Repository
public interface UploadSessionRepository extends TenantAwareRepository<UploadSession, String> {
    boolean existsByFileName(String fileName);
    boolean existsByFileNameAndStatusIsNot(String fileName, UploadSession.Status status);
} 