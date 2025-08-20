package com.thomasscott.catalogue.core.service;

import com.thomasscott.catalogue.core.dtos.request.FolderFilterDTO;
import com.thomasscott.catalogue.core.dtos.response.PaginatedFolderResponse;
import com.thomasscott.catalogue.core.entities.Folder;
import com.thomasscott.catalogue.core.entities.Folder.EnhancementStatus;

import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface FolderService {
    /**
     * Creates a new folder
     * @param tenantId the tenant ID
     * @param uploadSessionId the upload session ID
     * @param assignedTo the user ID of the assigned user
     * @param assignedBy the user ID of the assigner
     * @param name the name of the folder
     * @return the created folder
     */
    Folder createFolder(Long tenantId, String uploadSessionId, String assignedTo, String assignedBy, String name);

    /**
     * Updates an existing folder
     * @param folder the folder to update
     * @return the updated folder
     */
    Folder updateFolder(Folder folder);


    /**
     * Retrieves folders with filtering and search
     * @param filter the filter/search parameters
     * @param pageable the pagination information
     * @return a paginated response containing folders
     */
    PaginatedFolderResponse getFolders(FolderFilterDTO filter, Pageable pageable);

    /**
     * Assigns folders to a user
     * @param folderIds the list of folder IDs to assign
     * @param userId the ID of the user to assign the folders to
     */
    void assignFoldersToUser(List<String> folderIds, String userId);

    /**
     * Changes the enhancement status of a folder
     * @param folderId the ID of the folder to change the enhancement status of
     * @param enhancementStatus the new enhancement status
     */
    void changeEnhancementStatus(String folderId, EnhancementStatus enhancementStatus);

    /**
     * Retrieves folders assigned to a specific user with pagination
     * @param assignedTo the user ID
     * @param pageable the pagination information
     * @return a paginated response containing folders assigned to the user
     */
    PaginatedFolderResponse getFoldersByAssignedTo(String assignedTo, Pageable pageable);

    /**
     * Checks if folders exist by their IDs
     * @param folderIds the list of folder IDs to check
     * @return true if all folders exist, false otherwise
     */
    boolean existsByFolderIds(List<String> folderIds);

    /**
     * Retrieves a folder by its ID
     * @param folderId the ID of the folder to retrieve
     * @return the folder
     */
    Folder getFolderById(String folderId);

    /**
     * Retrieves all folders by their IDs
     * @param folderIds the list of folder IDs to retrieve
     * @return the list of folders
     */
    List<Folder> findAllByIds(List<String> folderIds);
} 