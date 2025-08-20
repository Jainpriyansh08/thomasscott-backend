package com.thomasscott.catalogue.core.dtos.request;

import com.thomasscott.catalogue.core.entities.Folder.EnhancementStatus;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
public record FolderEnhancementRequest (@NotBlank(message = "folderId cannot be null") String folderId, @NotNull(message = "enhancementStatus cannot be null") EnhancementStatus enhancementStatus) {};
