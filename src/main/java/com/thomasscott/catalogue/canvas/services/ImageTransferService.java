package com.thomasscott.catalogue.canvas.services;

public interface ImageTransferService {
    /**
     * Downloads an image from S3 and uploads it to Weshop, returning the Weshop image URL.
     * @param s3Key The S3 key of the image to transfer
     * @param originalFileName The original file name (for extension)
     * @return The image URL from Weshop
     */
    String transferS3ImageToWeshop(String s3Key, String originalFileName);
} 