package com.thomasscott.catalogue.marketplace.services.impl;

import com.thomasscott.catalogue.marketplace.dtos.BulkListingUpdateRequest;
import com.thomasscott.catalogue.marketplace.dtos.BulkListingUpdateResponse;
import com.thomasscott.catalogue.marketplace.dtos.ProcessingResult;
import com.thomasscott.catalogue.marketplace.dtos.ProcessingResult.ProcessingStatus;
import com.thomasscott.catalogue.marketplace.entities.Listing;
import com.thomasscott.catalogue.marketplace.repositories.ListingRepository;
import com.thomasscott.catalogue.marketplace.services.BulkListingUpdateService;
import com.thomasscott.catalogue.marketplace.state.ListingStatusStrategy;
import com.thomasscott.catalogue.marketplace.state.ListingStatusStrategyFactory;
import com.thomasscott.catalogue.security.SecurityUtils;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class BulkListingUpdateServiceImpl implements BulkListingUpdateService {
    
    private final ListingRepository listingRepository;
    private final SecurityUtils securityUtils;
    private final ListingStatusStrategyFactory strategyFactory;
    
    // Flexible column header mapping - following existing pattern of case-insensitive matching
    private static final Map<String, Set<String>> COLUMN_MAPPINGS = Map.of(
        "FOLDER_NAME", Set.of("folder name", "foldername", "folder_name", "name"),
        "STYLE_ID", Set.of("style id", "styleid", "style_id", "style"),
        "MARKETPLACE", Set.of("marketplace", "market place", "platform"),
        "LISTING_LINK", Set.of("listing link", "listinglink", "listing_link", "link", "url"),
        "LOT_NUMBER", Set.of("lot number", "lotnumber", "lot_number", "lot")
    );
    
    @Override
    @Transactional
    public BulkListingUpdateResponse processExcelUpload(MultipartFile file) {
        long startTime = System.currentTimeMillis();
        
        try {
            // 1. Parse Excel file
            List<BulkListingUpdateRequest> requests = parseExcelFile(file);
            
            // 2. Validate file size - following best practice of 1000 row limit
            if (requests.size() > 1000) {
                throw new IllegalArgumentException("Maximum 1000 rows allowed per upload");
            }
            
            // 3. Process requests and track results
            List<ProcessingResult> results = processRequests(requests);
            
            // 4. Build response
            return buildResponse(results, System.currentTimeMillis() - startTime);
            
        } catch (IOException e) {
            log.error("Error processing Excel file", e);
            throw new RuntimeException("Failed to process Excel file: " + e.getMessage());
        }
    }
    
    private List<BulkListingUpdateRequest> parseExcelFile(MultipartFile file) throws IOException {
        List<BulkListingUpdateRequest> requests = new ArrayList<>();
        
        try (Workbook workbook = new XSSFWorkbook(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);
            
            log.info("Excel file has {} physical rows", sheet.getPhysicalNumberOfRows());
            
            if (sheet.getPhysicalNumberOfRows() < 2) {
                throw new IllegalArgumentException("Excel file must contain at least a header row and one data row");
            }
            
            // Detect column positions from header row
            Row headerRow = sheet.getRow(0);
            Map<String, Integer> columnIndexes = detectColumns(headerRow);
            
            log.info("Detected column indexes: {}", columnIndexes);
            
            // Process data rows
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null || isEmptyRow(row)) {
                    log.debug("Skipping empty row {}", i);
                    continue;
                }
                
                BulkListingUpdateRequest request = parseRowToRequest(row, columnIndexes);
                if (request != null) {
                    log.debug("Parsed request from row {}: {}", i, request);
                    requests.add(request);
                } else {
                    log.debug("Failed to parse row {}", i);
                }
            }
        }
        
        log.info("Parsed {} requests from Excel file", requests.size());
        return requests;
    }
    
    private Map<String, Integer> detectColumns(Row headerRow) {
        Map<String, Integer> columnIndexes = new HashMap<>();
        
        for (int i = 0; i < headerRow.getLastCellNum(); i++) {
            String headerValue = getCellValueAsString(headerRow.getCell(i))
                .toLowerCase().trim();
            
            log.debug("Header cell {}: '{}'", i, headerValue);
            
            final int columnIndex = i; // Make variable final for lambda
            COLUMN_MAPPINGS.entrySet().stream()
                .filter(entry -> entry.getValue().contains(headerValue))
                .findFirst()
                .ifPresent(entry -> {
                    log.debug("Mapped header '{}' to column {}", headerValue, entry.getKey());
                    columnIndexes.put(entry.getKey(), columnIndex);
                });
        }
        
        // Validate required columns are present
        if (!columnIndexes.containsKey("FOLDER_NAME")) {
            throw new IllegalArgumentException("Required column 'Folder Name' not found in Excel file");
        }
        if (!columnIndexes.containsKey("MARKETPLACE")) {
            throw new IllegalArgumentException("Required column 'Marketplace' not found in Excel file");
        }
        // Note: LISTING_LINK is optional - it's only required for IN_PROGRESS → COMPLETED transitions
        
        return columnIndexes;
    }
    
    private BulkListingUpdateRequest parseRowToRequest(Row row, Map<String, Integer> columnIndexes) {
        try {
            String folderName = getCellValueAsString(row.getCell(columnIndexes.get("FOLDER_NAME")));
            String marketplace = getCellValueAsString(row.getCell(columnIndexes.get("MARKETPLACE")));
            String listingLink = columnIndexes.containsKey("LISTING_LINK") ? 
                getCellValueAsString(row.getCell(columnIndexes.get("LISTING_LINK"))) : null;
            
            if (folderName.trim().isEmpty() || marketplace.trim().isEmpty()) {
                return null; // Skip rows with missing required data
            }
            
            return BulkListingUpdateRequest.builder()
                .folderName(folderName.trim())
                .marketplace(marketplace.trim())
                .listingLink(listingLink != null ? listingLink.trim() : null)
                .styleId(columnIndexes.containsKey("STYLE_ID") ? 
                    getCellValueAsString(row.getCell(columnIndexes.get("STYLE_ID"))) : null)
                .lotNumber(columnIndexes.containsKey("LOT_NUMBER") ? 
                    getCellValueAsString(row.getCell(columnIndexes.get("LOT_NUMBER"))) : null)
                .build();
                
        } catch (Exception e) {
            log.warn("Error parsing row {}: {}", row.getRowNum(), e.getMessage());
            return null;
        }
    }
    
    private List<ProcessingResult> processRequests(List<BulkListingUpdateRequest> requests) {
        List<ProcessingResult> results = new ArrayList<>();
        Set<String> processedKeys = new HashSet<>();
        String currentUserId = securityUtils.getCurrentUserId();
        
        for (BulkListingUpdateRequest request : requests) {
            String key = request.getFolderName() + "|" + request.getMarketplace();
            
            // Check for duplicates
            if (processedKeys.contains(key)) {
                results.add(createDuplicateResult(request));
                continue;
            }
            
            processedKeys.add(key);
            
            try {
                // Process individual listing - each in its own transaction scope
                ProcessingResult result = processIndividualListing(request, currentUserId);
                results.add(result);
                
            } catch (Exception e) {
                log.warn("Failed to process listing for folder {} and marketplace {}: {}", 
                    request.getFolderName(), request.getMarketplace(), e.getMessage());
                results.add(createFailedResult(request, e.getMessage()));
            }
        }
        
        return results;
    }
    
    private ProcessingResult processIndividualListing(BulkListingUpdateRequest request, String currentUserId) {
        
        // 1. Find listing by folder name and marketplace
        Optional<Listing> listingOpt = listingRepository.findByFolderNameAndMarketplaceName(
            request.getFolderName(), request.getMarketplace()
        );
        
        if (listingOpt.isEmpty()) {
            throw new RuntimeException("Listing not found for folder: " + request.getFolderName() + 
                " and marketplace: " + request.getMarketplace());
        }
        
        Listing listing = listingOpt.get();
        
        // 2. Authorization check - following existing security pattern
        if (!isUserAuthorizedToUpdate(listing, currentUserId)) {
            throw new SecurityException("Not authorized to update listing for folder: " + request.getFolderName());
        }
        
        // 3. FSM Transitions: NA → IN_PROGRESS → COMPLETED
        // Reusing existing strategy pattern for consistency
        performStatusTransitions(listing, request.getListingLink());
        
        return ProcessingResult.builder()
            .folderName(request.getFolderName())
            .marketplace(request.getMarketplace())
            .status(ProcessingStatus.SUCCESSFUL)
            .listingId(listing.getListingId())
            .build();
    }
    
    private void performStatusTransitions(Listing listing, String listingLink) {
        
        // Transition 1: NA → IN_PROGRESS (if currently NA)
        if (listing.getStatus() == Listing.Status.NA) {
            ListingStatusStrategy strategy = strategyFactory.getStrategy(Listing.Status.IN_PROGRESS);
            strategy.validateTransition(listing, null);
            strategy.onTransition(listing, null);
            listingRepository.save(listing);
        }
        
        // Transition 2: IN_PROGRESS → COMPLETED
        // This will validate marketplace domain automatically via existing strategy
        if (listing.getStatus() == Listing.Status.IN_PROGRESS) {
            ListingStatusStrategy strategy = strategyFactory.getStrategy(Listing.Status.COMPLETED);
            strategy.validateTransition(listing, listingLink);
            strategy.onTransition(listing, listingLink);
            listingRepository.save(listing);
        } else {
            throw new IllegalStateException("Cannot transition to COMPLETED from status: " + listing.getStatus());
        }
    }
    
    private boolean isUserAuthorizedToUpdate(Listing listing, String currentUserId) {
        return listing.getAssignedTo() != null && 
               listing.getAssignedTo().getUserId().equals(currentUserId);
    }
    
    private ProcessingResult createDuplicateResult(BulkListingUpdateRequest request) {
        return ProcessingResult.builder()
            .folderName(request.getFolderName())
            .marketplace(request.getMarketplace())
            .status(ProcessingStatus.DUPLICATE)
            .build();
    }
    
    private ProcessingResult createFailedResult(BulkListingUpdateRequest request, String errorMessage) {
        return ProcessingResult.builder()
            .folderName(request.getFolderName())
            .marketplace(request.getMarketplace())
            .status(ProcessingStatus.FAILED)
            .errorMessage(errorMessage)
            .build();
    }
    
    private BulkListingUpdateResponse buildResponse(List<ProcessingResult> results, long processingTimeMs) {
        int successfulCount = (int) results.stream().filter(r -> r.getStatus() == ProcessingStatus.SUCCESSFUL).count();
        int failedCount = (int) results.stream().filter(r -> r.getStatus() == ProcessingStatus.FAILED).count();
        int duplicateCount = (int) results.stream().filter(r -> r.getStatus() == ProcessingStatus.DUPLICATE).count();
        
        return BulkListingUpdateResponse.builder()
            .totalProcessed(results.size())
            .successfulCount(successfulCount)
            .failedCount(failedCount)
            .duplicateCount(duplicateCount)
            .results(results)
            .processingTimeMs(processingTimeMs + " ms")
            .build();
    }
    
    private String getCellValueAsString(Cell cell) {
        if (cell == null) return "";
        
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                return String.valueOf((long) cell.getNumericCellValue());
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                return cell.getCachedFormulaResultType() == CellType.STRING ? 
                    cell.getStringCellValue() : String.valueOf((long) cell.getNumericCellValue());
            default:
                return "";
        }
    }
    
    private boolean isEmptyRow(Row row) {
        for (int i = 0; i < row.getLastCellNum(); i++) {
            Cell cell = row.getCell(i);
            if (cell != null && !getCellValueAsString(cell).trim().isEmpty()) {
                return false;
            }
        }
        return true;
    }
} 