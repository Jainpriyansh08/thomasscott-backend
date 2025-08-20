package com.thomasscott.catalogue.core.service.impl;

import com.thomasscott.catalogue.core.dtos.response.PaginationMetadata;
import com.thomasscott.catalogue.core.dtos.response.PaginatedFolderResponse;
import com.thomasscott.catalogue.core.entities.Folder;
import com.thomasscott.catalogue.core.entities.Folder.EnhancementStatus;
import com.thomasscott.catalogue.core.mappers.FolderMapper;
import com.thomasscott.catalogue.core.repositories.FolderRepository;
import com.thomasscott.catalogue.core.service.FolderService;
import com.thomasscott.catalogue.core.service.UserStatusAuditService;
import com.thomasscott.catalogue.core.service.impl.UserStatusAuditServiceImpl;
import com.thomasscott.catalogue.core.state.EnhancementStatusStrategyFactory;
import com.thomasscott.catalogue.security.SecurityUtils;
import com.thomasscott.catalogue.core.dtos.request.FolderFilterDTO;
import com.thomasscott.catalogue.core.specifications.FolderSpecification;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class FolderServiceImpl implements FolderService {

    private final FolderRepository folderRepository;
    private final FolderMapper folderMapper;
    private final EnhancementStatusStrategyFactory enhancementStatusFactory;
    private final SecurityUtils securityUtils;
    private final UserStatusAuditService auditService;

    @Override
    @Transactional
    public Folder createFolder(Long tenantId, String uploadSessionId, String assignedTo, String assignedBy, String name) {
        log.info("Creating folder for tenant: {}, upload session: {}, name: {} (assignedBy: {})", tenantId, uploadSessionId, name, assignedBy);
        
        Folder folder = Folder.builder()
                .folderId(UUID.randomUUID().toString())
                .uploadSessionId(uploadSessionId)
                .assignedTo(assignedTo)
                .assignedBy(assignedBy)
                .name(name)
                .enhancementStatus(EnhancementStatus.NOT_ASSIGNED)
                .listingStatus(Folder.ListingStatus.NA)
                .imageCount(0)
                .build();

        return folderRepository.save(folder);
    }

    @Override
    @Transactional
    public Folder updateFolder(Folder folder) {
        log.debug("Updating folder: {}", folder.getFolderId());
        return folderRepository.save(folder);
    }

    /**
     * Retrieves folders with filters and pagination        z
     * @param filter the filter/search parameters
     * @param pageable the pagination information
     * @return a paginated response containing folders
     */
    @Override
    @Transactional(readOnly = true)
    public PaginatedFolderResponse getFolders(FolderFilterDTO filter, Pageable pageable) {
        log.debug("Getting folders with filters and pagination - page: {}, size: {}", pageable.getPageNumber(), pageable.getPageSize());
        Page<Folder> folderPage = folderRepository.findAll(FolderSpecification.withFilters(filter), pageable);

        PaginationMetadata metadata = PaginationMetadata.builder()
            .page(folderPage.getNumber())
            .size(folderPage.getSize())
            .totalElements(folderPage.getTotalElements())
            .totalPages(folderPage.getTotalPages())
            .hasNext(folderPage.hasNext())
            .hasPrevious(folderPage.hasPrevious())
            .build();

        return PaginatedFolderResponse.builder()
            .content(folderMapper.toDTOList(folderPage.getContent()))
            .metadata(metadata)
            .build();
    }

    /**
     * Assigns folders to a user
     * @param folderIds the list of folder IDs to assign
     * @param userId the ID of the user to assign the folders to
     */
    @Override
    @Transactional
    public void assignFoldersToUser(List<String> folderIds, String userId) {
        List<Folder> folders = folderRepository.findAllById(folderIds);
        if (folders.isEmpty()) {
            throw new EntityNotFoundException("No folders found with the provided IDs");
        }
        String currentUserId = securityUtils.getCurrentUserId();
        folders.forEach(folder -> {
            EnhancementStatus oldStatus = folder.getEnhancementStatus();
            folder.setAssignedTo(userId);
            folder.setAssignedBy(currentUserId);
            // Only change status to ASSIGNED_FOR_GENERATION if current status is NOT_ASSIGNED
            if (folder.getEnhancementStatus() == EnhancementStatus.NOT_ASSIGNED) {
                folder.setEnhancementStatus(EnhancementStatus.ASSIGNED_FOR_GENERATION);
                // Record the status change for audit tracking
                auditService.recordStatusChange(folder, 
                    UserStatusAuditServiceImpl.mapEnhancementStatus(oldStatus), 
                    UserStatusAuditServiceImpl.mapEnhancementStatus(EnhancementStatus.ASSIGNED_FOR_GENERATION),
                    userId, currentUserId);
            }
        });
        folderRepository.saveAll(folders);
    }

    /**
     * Changes the enhancement status of a folder
     * @param folderId the ID of the folder to change the enhancement status of
     * @param enhancementStatus the new enhancement status
     */
    @Override
    @Transactional
    public void changeEnhancementStatus(String folderId, EnhancementStatus enhancementStatus) {
        log.debug("Changing enhancement status of folderId - {}", folderId);
        Folder folder = folderRepository.findById(folderId)
                .orElseThrow(() -> new EntityNotFoundException("Folder with folderId " + folderId + " not found"));
        
        EnhancementStatus currentStatus = folder.getEnhancementStatus();
        if (!enhancementStatusFactory.isTransitionAllowed(currentStatus, enhancementStatus)) {
            throw new IllegalArgumentException(
                String.format("Cannot change enhancement status from %s to %s", currentStatus, enhancementStatus)
            );
        }

        enhancementStatusFactory.getStrategy(enhancementStatus).onTransition(folder);
        folderRepository.save(folder);
        
        // Record the status change for audit tracking
        auditService.recordStatusChange(folder, 
            UserStatusAuditServiceImpl.mapEnhancementStatus(currentStatus), 
            UserStatusAuditServiceImpl.mapEnhancementStatus(enhancementStatus),
            folder.getAssignedTo(), securityUtils.getCurrentUserId());
    }

    @Override
    @Transactional(readOnly = true)
    public PaginatedFolderResponse getFoldersByAssignedTo(String assignedTo, Pageable pageable) {
        log.debug("Getting folders assigned to user: {} with pagination - page: {}, size: {}", assignedTo, pageable.getPageNumber(), pageable.getPageSize());
        Page<Folder> folderPage = folderRepository.findAllByAssignedTo(assignedTo, pageable);

        PaginationMetadata metadata = PaginationMetadata.builder()
            .page(folderPage.getNumber())
            .size(folderPage.getSize())
            .totalElements(folderPage.getTotalElements())
            .totalPages(folderPage.getTotalPages())
            .hasNext(folderPage.hasNext())
            .hasPrevious(folderPage.hasPrevious())
            .build();

        return PaginatedFolderResponse.builder()
            .content(folderMapper.toDTOList(folderPage.getContent()))
            .metadata(metadata)
            .build();
    }


    @Override
    @Transactional(readOnly = true)
    public boolean existsByFolderIds(List<String> folderIds) {
        return folderRepository.countByFolderIdIn(folderIds) == folderIds.size();
    }

    @Override
    @Transactional(readOnly = true)
    public Folder getFolderById(String folderId) {
        return folderRepository.findById(folderId)
                .orElseThrow(() -> new EntityNotFoundException("Folder with folderId " + folderId + " not found"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Folder> findAllByIds(List<String> folderIds) {
        return folderRepository.findAllById(folderIds);
    }
        
} 