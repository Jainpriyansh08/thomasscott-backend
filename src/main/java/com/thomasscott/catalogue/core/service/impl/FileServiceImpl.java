package com.thomasscott.catalogue.core.service.impl;

import com.thomasscott.catalogue.core.dtos.request.GeneratePresignedUrlRequest;
import com.thomasscott.catalogue.core.dtos.request.UploadImagesRequest;
import com.thomasscott.catalogue.core.dtos.response.PresignedUrlResponse;
import com.thomasscott.catalogue.core.entities.*;
import com.thomasscott.catalogue.core.enums.Article;
import com.thomasscott.catalogue.core.enums.Brand;
import com.thomasscott.catalogue.core.enums.Gender;
import com.thomasscott.catalogue.core.service.*;
import com.thomasscott.catalogue.core.utils.S3Utils;
import com.thomasscott.catalogue.core.utils.ZipUtils;
import com.thomasscott.catalogue.security.SecurityUtils;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.io.InputStream;
import java.io.File;
import java.net.URL;
import java.net.HttpURLConnection;

@Service
@RequiredArgsConstructor
@Slf4j
public class FileServiceImpl implements FileService {

    private final UploadSessionService uploadSessionService;
    private final S3Service s3Service;
    private final FolderService folderService;
    private final ImageService imageService;
    private final SecurityUtils securityUtils;
    private final ImageFolderService imageFolderService;


    /**
     * Creates an upload session and generates a presigned URL for it
     * @param request the request containing the file name, brand, article, and gender
     * @return the presigned URL and upload session ID
     */
    @Override
    public PresignedUrlResponse generatePresignedUrlForUpload(GeneratePresignedUrlRequest request) {
        uploadSessionService.validateFileName(request.fileName());
        // Generate S3 key
        String s3Key = s3Service.generateS3Key(request.fileName());

        // Create upload session in pending status
        UploadSession uploadSession = uploadSessionService.createUploadSession(
            request.fileName(),
            s3Key,
            UploadSession.Status.PENDING,
            request.brand(),
            request.article(),
            request.gender());
            
        log.info("Created upload session with ID: {}", uploadSession.getUploadSessionId());

        // Generate presigned URL for the upload
        String presignedUrl = s3Service.generatePresignedUrl(request.fileName(), s3Key, uploadSession);
        log.info("Generated presigned URL for upload session: {}", uploadSession.getUploadSessionId());

        return new PresignedUrlResponse(presignedUrl, uploadSession.getUploadSessionId());
    }

    /**
     * updates the upload session status to uploaded_zip
     * Gets the S3 key for an upload session
     * downloads the zip file, extracts the contents,
     * creates entries to the folder and image tables
     * updates the upload session status to processed
     */
    @Override
    public void uploadImages(UploadImagesRequest request) {
        // Update upload session status to uploaded_zip
        uploadSessionService.updateStatus(request.uploadSessionId(), UploadSession.Status.UPLOADED_ZIP);

        // Get tenant ID and user ID
        Long tenantId = Long.parseLong(securityUtils.getCurrentTenantId());
        String userName = securityUtils.getCurrentUserEmail();
        String userId = securityUtils.getCurrentUserId();

        // Get S3 key for upload session
        String s3Key = uploadSessionService.getS3Key(request.uploadSessionId());
        String fileName = s3Service.getFileName(s3Key);
        log.info("Processing zip file with S3 key: {}", s3Key);

        // Download and process zip file
        try (InputStream zipInputStream = s3Service.downloadFile(s3Key)) {
            log.info("Successfully downloaded zip file from S3");
            
            // Extract zip to temp directory
            File tempDir = ZipUtils.extractZipToTempDir(zipInputStream);
            log.info("Extracted zip to temporary directory: {}", tempDir.getAbsolutePath());

            try {
                // Generate S3 prefix using userName
                String s3Prefix = S3Utils.generateImageS3Key(tenantId, userName, fileName);
                
                // Upload the entire directory to S3 using S3Service
                s3Service.uploadDirectoryToS3(tempDir, s3Prefix);
                
                // Process the directory and create folder/image entries
                imageFolderService.processExtractedDirectory(tempDir, tenantId,userId, userName, request.uploadSessionId().toString());
                
                // Update status to processed
                uploadSessionService.updateStatus(request.uploadSessionId().toString(), UploadSession.Status.PROCESSED);
                log.info("Successfully processed and uploaded all files to S3");
            } finally {
                // Clean up temp directory
                ZipUtils.deleteDirectory(tempDir);
            }
        } catch (IOException e) {
            log.error("Error processing zip file: {}", e.getMessage(), e);
            handleUploadError(request.uploadSessionId().toString(), e);
        }
    }

    @Transactional
    private void handleUploadError(String uploadSessionId, Exception e) {
        log.error("Error processing zip file: {}", e.getMessage(), e);
        uploadSessionService.updateStatus(uploadSessionId, UploadSession.Status.FAILED);
        throw new RuntimeException("Failed to process zip file", e);
    }

    @Override
    public void processExcelAndUploadImages(MultipartFile file) {
        String excelFileName = file.getOriginalFilename();
        if (excelFileName == null || !excelFileName.endsWith(".xlsx")) {
            throw new IllegalArgumentException("Only .xlsx files are supported");
        }
        String username = securityUtils.getCurrentUserEmail();
        String mainFolderName = username + "_" + excelFileName.substring(0, excelFileName.lastIndexOf('.'));
        Long tenantId = Long.parseLong(securityUtils.getCurrentTenantId());
        String userId = securityUtils.getCurrentUserId();
        String s3BasePrefix = String.format("tenants/%d/uploads/%s/", tenantId, mainFolderName);
        try (Workbook workbook = new XSSFWorkbook(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);
            for (int i = 1; i <= sheet.getLastRowNum(); i++) { // Assuming first row is header
                Row row = sheet.getRow(i);
                if (row == null) continue;
                // Columns: styleId(0), brand(1), gender(2), article(3), image1(4), ...
                String styleId = getCellString(row, 0);
                String brandStr = getCellString(row, 1);
                String genderStr = getCellString(row, 2);
                String articleStr = getCellString(row, 3);
                if (styleId.isEmpty() || brandStr.isEmpty() || genderStr.isEmpty() || articleStr.isEmpty()) continue;
                try {
                    Brand brand = Brand.fromLabel(brandStr);
                    Gender gender = Gender.fromLabel(genderStr);
                    Article article = Article.fromLabel(articleStr);
                    String s3Key = s3BasePrefix + styleId + "/";
                    // Create upload session for this row
                    UploadSession uploadSession = uploadSessionService.createUploadSession(
                        styleId, // fileName (using styleId for uniqueness)
                        s3Key,
                        UploadSession.Status.PENDING,
                        brand,
                        article,
                        gender
                    );
                    // Create folder entry for this styleId
                    Folder folder = folderService.createFolder(tenantId, uploadSession.getUploadSessionId(), null, userId, styleId);
                    int imageCount = 0;
                    for (int j = 4; j < row.getLastCellNum(); j++) { // image links from fifth column onwards
                        String imageUrl = getCellString(row, j);
                        if (imageUrl.isEmpty()) continue;
                        try {
                            byte[] imageBytes = downloadImage(imageUrl);
                            String imageName = imageUrl.substring(imageUrl.lastIndexOf('/') + 1).split("[?&#]")[0];
                            String imageS3Key = s3Key + imageName;
                            s3Service.uploadImage(imageBytes, imageS3Key);
                            imageService.createImage(folder.getFolderId(), tenantId, imageS3Key, false);
                            imageCount++;
                            log.info("Uploaded and recorded image for styleId {}: {}", styleId, imageS3Key);
                        } catch (Exception e) {
                            log.error("Failed to process image for styleId {} from URL {}: {}", styleId, imageUrl, e.getMessage());
                        }
                    }
                    // Update folder image count
                    folder.setImageCount(imageCount);
                    folderService.updateFolder(folder);
                } catch (Exception e) {
                    log.error("Failed to process row {}: {}", i, e.getMessage());
                }
            }
        } catch (Exception e) {
            log.error("Failed to process Excel file: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to process Excel file", e);
        }
    }

    private String getCellString(Row row, int cellIdx) {
        Cell cell = row.getCell(cellIdx);
        if (cell == null) return "";
        DataFormatter formatter = new DataFormatter();
        return formatter.formatCellValue(cell).trim();
    }

    private byte[] downloadImage(String imageUrl) throws Exception {
        URL url = new URL(imageUrl);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("GET");
        connection.setConnectTimeout(10000);
        connection.setReadTimeout(10000);
        try (InputStream in = connection.getInputStream()) {
            return in.readAllBytes();
        }
    }
} 