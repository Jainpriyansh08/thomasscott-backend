package com.thomasscott.catalogue.core.service.impl;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import com.thomasscott.catalogue.core.entities.UploadSession;
import com.thomasscott.catalogue.core.service.S3Service;
import com.thomasscott.catalogue.security.SecurityUtils;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PresignedPutObjectRequest;

@Service
@Slf4j
@RequiredArgsConstructor
public class S3ServiceImpl implements S3Service {

    @Value("${aws.s3.bucket}")
    private String bucketName;

    @Value("${aws.s3.presigned-url.duration-minutes:1440}") // Default to 24 hours
    private int presignedGetUrlDurationMinutes;

    private final S3Presigner s3Presigner;
    private final S3Client s3Client;
    private final SecurityUtils securityUtils;

    @Override
    public String generatePresignedUrl(String fileName, String s3Key, UploadSession uploadSession) {
        String tenantId = securityUtils.getCurrentTenantId();

        log.info("Generating presigned URL for tenant: {}, file:s {}, s3Key: {}", tenantId, fileName, s3Key);

        PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(s3Key)
                .build();

        PresignedPutObjectRequest presignedRequest = s3Presigner.presignPutObject(p -> p
                .putObjectRequest(putObjectRequest)
                .signatureDuration(Duration.ofMinutes(10))); // URL valid for 10 minutes

        String url = presignedRequest.url().toString();
        log.debug("Generated presigned URL for key: {}", s3Key);
        
        return url;
    }

    @Override
    public String generateS3Key(String fileName) {
        String tenantId = securityUtils.getCurrentTenantId();
        String userName = securityUtils.getCurrentUserEmail();
        
        return String.format("tenants/%s/uploads/%s_%s.zip", tenantId, userName, fileName.replace(".zip", ""));
    }

    @Override
    public InputStream downloadFile(String s3Key) {
        log.info("Downloading file from S3: {}", s3Key);
        GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                .bucket(bucketName)
                .key(s3Key)
                .build();

        return s3Client.getObject(getObjectRequest);
    }

    @Override
    public void uploadDirectoryToS3(File rootDir, String s3Prefix) {
        Path rootPath = rootDir.toPath();

        try {
            Files.walk(rootPath)
                .filter(Files::isRegularFile)
                .forEach(filePath -> {
                    // Get the relative path and remove the first folder name
                    Path relativePath = rootPath.relativize(filePath);
                    String[] parts = relativePath.toString().split("/");
                    if (parts.length > 1) {
                        // Skip the first folder name and join the rest
                        String relativeKey = String.join("/", Arrays.copyOfRange(parts, 1, parts.length));
                        String s3Key = s3Prefix + "/" + relativeKey.replace("\\", "/"); // Windows fix

                        s3Client.putObject(
                            PutObjectRequest.builder()
                                .bucket(bucketName)
                                .key(s3Key)
                                .build(),
                            filePath
                        );

                        log.info("Uploaded: {}", s3Key);
                    }
                });
        } catch (IOException e) {
            log.error("Error uploading directory to S3: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to upload directory to S3", e);
        }
    }

    @Override
    public String getFileName(String s3Key) {
        String zipName = s3Key.substring(s3Key.lastIndexOf("/") + 1).replace(".zip", "");
        return zipName.contains("_") ? zipName.substring(zipName.indexOf("_") + 1) : zipName;
    }

    @Override
    @Cacheable(value = "presignedUrls", cacheManager = "presignedUrlCacheManager", key = "#s3Key", unless = "#result == null")
    public String generatePresignedGetUrl(String s3Key) {
        log.info("Generating new presigned URL for getting object: {}", s3Key);

        GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                .bucket(bucketName)
                .key(s3Key)
                .build();

        GetObjectPresignRequest getObjectPresignRequest = GetObjectPresignRequest.builder()
                .signatureDuration(Duration.ofMinutes(presignedGetUrlDurationMinutes))
                .getObjectRequest(getObjectRequest)
                .build();

        String url = s3Presigner.presignGetObject(getObjectPresignRequest).url().toString();
        log.debug("Generated presigned URL for key: {} valid for {} minutes", s3Key, presignedGetUrlDurationMinutes);
        
        return url;
    }

    @Override
    public Map<String, String> generatePresignedGetUrls(List<String> s3Keys) {
        log.info("Generating presigned URLs for {} objects", s3Keys.size());
        
        return s3Keys.stream()
            .collect(Collectors.toMap(
                key -> key,
                this::generatePresignedGetUrl
            ));
    }

    @Override
    public String uploadImage(byte[] imageBytes, String s3Key) {
        s3Client.putObject(
            PutObjectRequest.builder().bucket(bucketName).key(s3Key).build(),
            software.amazon.awssdk.core.sync.RequestBody.fromBytes(imageBytes)
        );
        return s3Key;
    }
} 