package com.thomasscott.catalogue.core.service;

import com.thomasscott.catalogue.core.entities.UploadSession;
import java.io.File;
import java.io.InputStream;
import java.util.List;
import java.util.Map;
/**
 * Service for S3 operations 
 */
public interface S3Service {
    /**
     * Generates a presigned URL for a file
     * @param fileName the file name
     * @param s3Key the S3 key of the file
     * @param uploadSession the upload session
     * @return the presigned URL
     */
    String generatePresignedUrl(String fileName, String s3Key, UploadSession uploadSession);

    /**
     * Generates an S3 key for a file
     * @param fileName the file name
     * @return the S3 key
     */
    String generateS3Key(String fileName);
    
    /**
     * Downloads a file from S3
     * @param s3Key the S3 key of the file to download
     * @return InputStream containing the file data
     */
    InputStream downloadFile(String s3Key);

    /** 
     * Uploads a directory to S3 along with all its contents
     * @param rootDir the root directory to upload
     * @param s3Prefix the S3 prefix to upload the directory to
     */
    void uploadDirectoryToS3(File rootDir, String s3Prefix);

    /**
     * Gets the file name from an S3 key
     * @param s3Key the S3 key of the file to get the name of
     * @return the file name
     */
    String getFileName(String s3Key);

    /**
     * Generates a presigned URL for getting an object
     * @param s3Key the S3 key of the object
     * @return the presigned URL
     */
    String generatePresignedGetUrl(String s3Key);

    /**
     * Generates presigned URLs for multiple objects in a batch
     * @param s3Keys list of S3 keys
     * @return map of S3 keys to their presigned URLs
     */
    Map<String, String> generatePresignedGetUrls(List<String> s3Keys);

    /**
     * Uploads an image to S3 from a byte array
     * @param imageBytes the image data
     * @param s3Key the S3 key to upload to
     * @return the S3 key
     */
    String uploadImage(byte[] imageBytes, String s3Key);
}