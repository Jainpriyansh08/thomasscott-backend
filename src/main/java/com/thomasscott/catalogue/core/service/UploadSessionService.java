package com.thomasscott.catalogue.core.service;

import com.thomasscott.catalogue.core.entities.UploadSession;
import com.thomasscott.catalogue.core.enums.Article;
import com.thomasscott.catalogue.core.enums.Brand;
import com.thomasscott.catalogue.core.enums.Gender;

public interface UploadSessionService {
    void validateFileName(String fileName);
    UploadSession createUploadSession(
            String fileName, 
            String s3Key, 
            UploadSession.Status status,
            Brand brand,
            Article article,
            Gender gender);

    /**
     * Gets the S3 key for an upload session
     * @param uploadSessionId the upload session ID
     * @return the S3 key
     */
    String getS3Key(String uploadSessionId);

    /**
     * Updates the status of an upload session
     * @param uploadSessionId the upload session ID
     * @param status the new status
     */
    void updateStatus(String uploadSessionId, UploadSession.Status status);
} 