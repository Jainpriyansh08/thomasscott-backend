package com.thomasscott.catalogue.core.mappers;

import java.util.List;

import org.mapstruct.Mapper;

import com.thomasscott.catalogue.core.dtos.ImageDTO;
import com.thomasscott.catalogue.core.entities.Image;

@Mapper(componentModel = "spring")
public interface ImageMapper {
    ImageDTO toImageDTO(Image image);
    List<ImageDTO> toImageDTOList(List<Image> images);
}
