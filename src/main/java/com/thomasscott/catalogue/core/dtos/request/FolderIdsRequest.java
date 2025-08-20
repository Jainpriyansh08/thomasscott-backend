package com.thomasscott.catalogue.core.dtos.request;

import java.util.List;

import lombok.Data;

@Data
public class FolderIdsRequest {
    private List<String> folderIds;
}
