package com.thomasscott.catalogue.core.mappers;

import java.util.List;

import org.mapstruct.Mapper;

import com.thomasscott.catalogue.core.dtos.response.FolderDTO;
import com.thomasscott.catalogue.core.entities.Folder;

@Mapper(componentModel = "spring")
public interface FolderMapper {
    FolderDTO toDTO(Folder folder);
    List<FolderDTO> toDTOList(List<Folder> folders);
}