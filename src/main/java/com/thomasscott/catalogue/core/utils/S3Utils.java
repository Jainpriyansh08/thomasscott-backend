package com.thomasscott.catalogue.core.utils;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public final class S3Utils {

    private S3Utils() {
        throw new UnsupportedOperationException("Utility class");
    }

    /**
     * Generates an S3 key for an image
     * @param tenantId the tenant ID
     * @param userName the user's name/email
     * @param fileName the file name
     * @return the generated S3 key
     */
    public static String generateImageS3Key(Long tenantId, String userName, String fileName) {
        // If fileName is empty, just return the base path
         if (fileName == null || fileName.isEmpty()) {
             return String.format("tenants/%d/uploads/%s/", tenantId, userName);
         }
        
        // Split the path and take only the last two parts (folder and file)
        String[] parts = fileName.split("/");

        if (parts.length >= 2) {
        String folderName = parts[parts.length - 2];
        String imageName = parts[parts.length - 1];
            return String.format("tenants/%d/uploads/%s_%s/%s", 
                tenantId, userName, folderName, imageName);
        }

        return String.format("tenants/%d/uploads/%s_%s", 
            tenantId, userName, fileName);
    }
} 