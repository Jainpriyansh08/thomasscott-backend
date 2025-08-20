package com.thomasscott.catalogue.marketplace.services;

import com.thomasscott.catalogue.marketplace.dtos.ListingResponseDTO;
import com.thomasscott.catalogue.marketplace.dtos.CreateListingDTO;
import com.thomasscott.catalogue.marketplace.entities.Listing;
import com.thomasscott.catalogue.core.entities.Folder;
import com.thomasscott.catalogue.security.entities.User;
import com.thomasscott.catalogue.marketplace.entities.Marketplace;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.IterableMapping;
import org.mapstruct.AfterMapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ListingMapper {
    @Mapping(target = "folderId", source = "folder.folderId")
    @Mapping(target = "name", source = "folder.name")
    @Mapping(target = "listingId", source = "listingId")
    @Mapping(target = "marketplace", source = "marketplace", qualifiedByName = "toMarketplaceDTO")
    @Mapping(target = "assignedTo", source = "assignedTo", qualifiedByName = "toAssignedToDTO")
    @Mapping(target = "listingStatus", source = "status")
    @Mapping(target = "listingLink", source = "listingLink")
    ListingResponseDTO toDto(Listing listing);

    @Mapping(target = "listingId", ignore = true)
    @Mapping(source = "folderId", target = "folder.folderId")
    @Mapping(source = "marketplaceId", target = "marketplace.marketplaceId")
    @Mapping(target = "assignedTo", ignore = true)
    @Mapping(target = "status", constant = "NA")
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "listingLink", ignore = true)
    Listing toEntity(CreateListingDTO dto);

    @AfterMapping
    default void setTenantId(@MappingTarget Listing listing, CreateListingDTO dto) {
        if (dto.getTenantId() != null) {
            listing.setTenantId(Long.parseLong(dto.getTenantId()));
        }
    }

    @IterableMapping(elementTargetType = ListingResponseDTO.class)
    List<ListingResponseDTO> toDtoList(List<Listing> listings);

    @IterableMapping(elementTargetType = Listing.class)
    List<Listing> toEntityList(List<CreateListingDTO> dtos);

    @Named("folderIdToFolder")
    default Folder folderIdToFolder(String id) {
        if (id == null) return null;
        return Folder.builder().folderId(id).build();
    }

    @Named("marketplaceIdToMarketplace")
    default Marketplace marketplaceIdToMarketplace(String id) {
        if (id == null) return null;
        return Marketplace.builder().marketplaceId(id).build();
    }

    @Named("userIdToUser")
    default User userIdToUser(String id) {
        if (id == null) return null;
        return User.builder().userId(id).build();
    }

    @Named("toMarketplaceDTO")
    default ListingResponseDTO.MarketplaceDTO toMarketplaceDTO(com.thomasscott.catalogue.marketplace.entities.Marketplace marketplace) {
        if (marketplace == null) return null;
        ListingResponseDTO.MarketplaceDTO dto = new ListingResponseDTO.MarketplaceDTO();
        dto.setName(marketplace.getName());
        return dto;
    }

    @Named("toAssignedToDTO")
    default ListingResponseDTO.AssignedToDTO toAssignedToDTO(com.thomasscott.catalogue.security.entities.User user) {
        if (user == null) return null;
        ListingResponseDTO.AssignedToDTO dto = new ListingResponseDTO.AssignedToDTO();
        dto.setUserId(user.getUserId());
        dto.setName(user.getName());
        return dto;
    }
} 