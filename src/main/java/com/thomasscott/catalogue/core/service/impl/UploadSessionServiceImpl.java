package com.thomasscott.catalogue.core.service.impl;

import com.thomasscott.catalogue.core.enums.Article;
import com.thomasscott.catalogue.core.enums.Brand;
import com.thomasscott.catalogue.core.enums.Gender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.thomasscott.catalogue.core.entities.UploadSession;
import com.thomasscott.catalogue.core.repositories.UploadSessionRepository;
import com.thomasscott.catalogue.core.service.UploadSessionService;
import com.thomasscott.catalogue.security.SecurityUtils;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class UploadSessionServiceImpl implements UploadSessionService {

    private final UploadSessionRepository uploadSessionRepository;
    private final SecurityUtils securityUtils;

    @Override
    @Transactional(readOnly = true)
    public void validateFileName(String fileName) {
        if (uploadSessionRepository.existsByFileNameAndStatusIsNot(fileName, UploadSession.Status.FAILED)) {
            throw new IllegalArgumentException("File with this name already exists for this tenant");
        }
    }

    @Override
    @Transactional
    public UploadSession createUploadSession(
            String fileName, 
            String s3Key, 
            UploadSession.Status status,
            Brand brand,
            Article article,
            Gender gender) {
        String userId = securityUtils.getCurrentUserId();
        
        UploadSession uploadSession = UploadSession.builder()
            .uploadSessionId(java.util.UUID.randomUUID().toString())
            .userId(userId)
            .fileName(fileName)
            .s3Key(s3Key)
            .status(status)
            .brand(brand)
            .article(article)
            .gender(gender)
            .build();

        return uploadSessionRepository.save(uploadSession);
    }

    // get the s3 key for the upload session
    // check the status of the upload session
    // if the status is UPLOADED_ZIP, return the s3 key
    // if the status is not UPLOADED_ZIP, throw an exception
    @Override
    @Transactional(readOnly = true)
    public String getS3Key(String uploadSessionId) {
        UploadSession uploadSession = uploadSessionRepository.findById(uploadSessionId)
                .orElseThrow(() -> new IllegalArgumentException("Upload session not found"));
        if (uploadSession.getStatus() != UploadSession.Status.UPLOADED_ZIP) {
            throw new IllegalArgumentException("Upload session is not in the correct status");
        }
        return uploadSession.getS3Key();
    }

    @Override
    @Transactional
    public void updateStatus(String uploadSessionId, UploadSession.Status status) {
        UploadSession uploadSession = uploadSessionRepository.findById(uploadSessionId)
                .orElseThrow(() -> new IllegalArgumentException("Upload session not found"));
        uploadSession.setStatus(status);
        uploadSessionRepository.save(uploadSession);
        log.info("Updated upload session {} status to {}", uploadSessionId, status);
    }
} 