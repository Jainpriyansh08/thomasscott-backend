package com.thomasscott.catalogue.marketplace.services.impl;

import com.thomasscott.catalogue.marketplace.dtos.CreateListingDTO;
import com.thomasscott.catalogue.marketplace.dtos.ListingWithDetailsProjection;
import com.thomasscott.catalogue.marketplace.entities.Marketplace;
import com.thomasscott.catalogue.marketplace.repositories.ListingRepository;
import com.thomasscott.catalogue.marketplace.services.ListingService;
import com.thomasscott.catalogue.marketplace.services.ListingMapper;
import com.thomasscott.catalogue.marketplace.services.MarketplaceService;
import com.thomasscott.catalogue.security.SecurityUtils;
import com.thomasscott.catalogue.core.entities.Folder;
import com.thomasscott.catalogue.core.repositories.FolderRepository;
import com.thomasscott.catalogue.core.repositories.ImageRepository;
import com.thomasscott.catalogue.core.service.S3Service;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import com.thomasscott.catalogue.marketplace.entities.Listing;
import com.thomasscott.catalogue.marketplace.state.ListingStatusStrategy;
import com.thomasscott.catalogue.marketplace.state.ListingStatusStrategyFactory;
import com.thomasscott.catalogue.marketplace.dtos.ListingFilterDTO;
import org.springframework.data.jpa.domain.Specification;
import com.thomasscott.catalogue.marketplace.specifications.ListingSpecification;
import com.thomasscott.catalogue.marketplace.dtos.PaginatedListingResponse;
import com.thomasscott.catalogue.core.dtos.response.PaginationMetadata;
import com.thomasscott.catalogue.security.repository.UserRepository;
import com.thomasscott.catalogue.security.entities.User;

@Slf4j
@Service
@RequiredArgsConstructor
public class ListingServiceImpl implements ListingService {
    private final ListingRepository listingRepository;
    private final ListingMapper listingMapper;
    private final FolderRepository folderRepository;
    private final MarketplaceService marketplaceService;
    private final SecurityUtils securityUtils;
    @Autowired
    private ListingStatusStrategyFactory listingStatusStrategyFactory;
    private final UserRepository userRepository;
    private final ImageRepository imageRepository;
    private final S3Service s3Service;

    @Override
    @Transactional
    public void createListingForFolder(String folderId) {
        log.debug("Creating listings for folder: {}", folderId);
        
        // Get folder details
        Folder folder = folderRepository.findById(folderId)
            .orElseThrow(() -> new EntityNotFoundException("Folder not found"));

        // Get all marketplaces (tenant filtering will be handled separately)
        List<Marketplace> marketplaces = marketplaceService.getAllMarketplaces();
        
        // Get existing listings for this folder
        Set<String> existingMarketplaceIds = listingRepository.findAllByFolder_FolderId(folderId)
            .stream()
            .map(listing -> listing.getMarketplace().getMarketplaceId())
            .collect(Collectors.toSet());
        
        // Create DTOs for new listings, excluding existing ones
        List<CreateListingDTO> newListingDtos = marketplaces.stream()
            .filter(marketplace -> !existingMarketplaceIds.contains(marketplace.getMarketplaceId()))
            .map(marketplace -> CreateListingDTO.builder()
                .folderId(folder.getFolderId())
                .tenantId(folder.getTenantId().toString())
                .marketplaceId(marketplace.getMarketplaceId())
                .build())
            .collect(Collectors.toList());

        if (!newListingDtos.isEmpty()) {
            log.debug("Creating {} new listings for folder {}", newListingDtos.size(), folderId);
            // Convert DTOs to entities and save all in batch
            listingRepository.saveAll(listingMapper.toEntityList(newListingDtos));
        } else {
            log.debug("No new listings to create for folder {}", folderId);
        }
    }

    @Override
    public Page<ListingWithDetailsProjection> getAllListings(Pageable pageable) {
        Long tenantId = Long.parseLong(securityUtils.getCurrentTenantId());
        if (securityUtils.isAdmin()) {
            // Admin: return all listings
            return listingRepository.findAllWithDetails(tenantId, pageable);
        } else {
            // Regular user: return only listings assigned to them
            String userId = securityUtils.getCurrentUserId();
            return listingRepository.findAllWithDetailsByAssignedTo(userId, tenantId, pageable);
        }
    }

    @Override
    public PaginatedListingResponse getAllListings(ListingFilterDTO filter, Pageable pageable) {
        Specification<Listing> spec = ListingSpecification.withFilters(filter);
        Page<Listing> listingPage = listingRepository.findAll(spec, pageable);

        PaginationMetadata metadata = PaginationMetadata.builder()
            .page(listingPage.getNumber())
            .size(listingPage.getSize())
            .totalElements(listingPage.getTotalElements())
            .totalPages(listingPage.getTotalPages())
            .hasNext(listingPage.hasNext())
            .hasPrevious(listingPage.hasPrevious())
            .build();

        return PaginatedListingResponse.builder()
            .content(listingMapper.toDtoList(listingPage.getContent()))
            .metadata(metadata)
            .build();
    }

    @Override
    @Transactional(readOnly = true)
    public Listing findById(String listingId) {
        log.info("Finding listing by ID: {}", listingId);
        return listingRepository.findById(listingId)
            .orElseThrow(() -> new EntityNotFoundException("Listing not found with ID: " + listingId));
    }

    @Override
    @Transactional
    public void changeListingStatus(String listingId, Listing.Status status, String listingLink) {
        var listing = listingRepository.findById(listingId)
            .orElseThrow(() -> new EntityNotFoundException("Listing not found"));
        ListingStatusStrategy strategy = listingStatusStrategyFactory.getStrategy(status);
        strategy.validateTransition(listing, listingLink);
        strategy.onTransition(listing, listingLink);
        listingRepository.save(listing);
        log.info("Changed status of listing {} to {}", listingId, status);
    }

    @Override
    @Transactional
    public void assignListingsToUser(List<String> listingIds, String userId) {
        List<Listing> listings = listingRepository.findAllById(listingIds);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User with userId " + userId + " not found"));
        listings.forEach(listing -> listing.setAssignedTo(user));
        listingRepository.saveAll(listings);
    }
} 