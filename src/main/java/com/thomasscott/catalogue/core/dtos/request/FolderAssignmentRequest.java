package com.thomasscott.catalogue.core.dtos.request;

import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FolderAssignmentRequest {

    @NotEmpty(message = "Folder IDs cannot be empty")
    private List<String> folderIds;
    @NotBlank(message = "User ID cannot be blank")
    private String userId;
}