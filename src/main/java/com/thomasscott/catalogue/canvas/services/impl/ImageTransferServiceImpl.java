package com.thomasscott.catalogue.canvas.services.impl;

import com.thomasscott.catalogue.canvas.services.ImageTransferService;
import com.thomasscott.catalogue.core.service.S3Service;
import com.thomasscott.catalogue.canvas.services.WeshopService;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import java.io.*;
import com.thomasscott.catalogue.utils.InputStreamMultipartFile;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
@Slf4j
public class ImageTransferServiceImpl implements ImageTransferService {
    private final S3Service s3Service;
    private final WeshopService weshopService;

    @Override
    public String transferS3ImageToWeshop(String s3Key, String originalFileName) {
        String ext = originalFileName.contains(".") ? originalFileName.substring(originalFileName.lastIndexOf('.')) : "";
        File tempFile = null;
        try (InputStream is = s3Service.downloadFile(s3Key)) {
            tempFile = File.createTempFile("image-", ext);
            try (OutputStream os = new FileOutputStream(tempFile)) {
                byte[] buffer = new byte[8192];
                int bytesRead;
                while ((bytesRead = is.read(buffer)) != -1) {
                    os.write(buffer, 0, bytesRead);
                }
            }
            // Create MultipartFile from tempFile
            try (InputStream fileIs = new FileInputStream(tempFile)) {
                MultipartFile multipartFile = new InputStreamMultipartFile(
                    fileIs, // form field name
                    originalFileName, // original file name
                    "image/png", // or detect content type if needed
                    "image"
                );
                String imageUrl = weshopService.uploadImage(multipartFile);
                log.info("Transferred S3 image {} to Weshop. Weshop URL: {}", s3Key, imageUrl);
                return imageUrl;
            }
        } catch (IOException e) {
            log.error("Failed to transfer S3 image {} to Weshop", s3Key, e);
            throw new RuntimeException("Failed to transfer S3 image to Weshop", e);
        } finally {
            if (tempFile != null && tempFile.exists()) {
                if (!tempFile.delete()) {
                    log.warn("Failed to delete temp file: {}", tempFile.getAbsolutePath());
                }
            }
        }
    }
} 