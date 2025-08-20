package com.thomasscott.catalogue.canvas.mappers;

import com.thomasscott.catalogue.canvas.dtos.FashionModelDTO;
import com.thomasscott.catalogue.canvas.entities.FashionModel;

import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface FashionModelMapper {
    FashionModelDTO toDTO(FashionModel fashionModel);
}