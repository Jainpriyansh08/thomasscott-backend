package com.thomasscott.catalogue.canvas.mappers;

import com.thomasscott.catalogue.canvas.entities.Location;

import org.mapstruct.Mapper;

import com.thomasscott.catalogue.canvas.dtos.LocationDTO;

@Mapper(componentModel = "spring")
public interface LocationMapper {
    LocationDTO toDTO(Location location);
}
