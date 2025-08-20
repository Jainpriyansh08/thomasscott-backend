package com.thomasscott.catalogue.canvas.mappers;

import com.thomasscott.catalogue.canvas.dtos.CanvasJobImageDto;
import com.thomasscott.catalogue.canvas.entities.CanvasJobImage;
import com.thomasscott.catalogue.canvas.entities.CanvasJob;
import com.thomasscott.catalogue.core.entities.Image;
import com.thomasscott.catalogue.core.entities.Folder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CanvasJobImageMapper {

    @Mapping(target = "job", expression = "java(jobIdToJob(dto.getJobId()))")
    @Mapping(target = "image", expression = "java(imageIdToImage(dto.getImageId()))")
    @Mapping(target = "folder", expression = "java(folderIdToFolder(dto.getFolderId()))")
    CanvasJobImage toEntity(CanvasJobImageDto dto);

    @Mapping(target = "jobId", source = "job.jobId")
    @Mapping(target = "imageId", source = "image.imageId")
    @Mapping(target = "folderId", source = "folder.folderId")
    CanvasJobImageDto toDto(CanvasJobImage entity);

    default Folder folderIdToFolder(String folderId) {
        return folderId == null ? null : Folder.builder().folderId(folderId).build();
    }
    default Image imageIdToImage(String imageId) {
        return imageId == null ? null : Image.builder().imageId(imageId).build();
    }
    default CanvasJob jobIdToJob(String jobId) {
        return jobId == null ? null : CanvasJob.builder().jobId(jobId).build();
    }
} 