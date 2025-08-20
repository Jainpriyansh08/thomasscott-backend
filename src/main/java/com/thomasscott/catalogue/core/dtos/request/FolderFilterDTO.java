package com.thomasscott.catalogue.core.dtos.request;

import com.thomasscott.catalogue.core.entities.Folder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.Instant;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FolderFilterDTO {
    private String name;
    private Folder.EnhancementStatus status;
    private List<String> assignedTo;
    private Instant startDate;
    private Instant endDate;
    private List<String> folderIds;
} 