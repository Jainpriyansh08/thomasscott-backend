package com.thomasscott.catalogue.marketplace.services.impl;

import com.thomasscott.catalogue.marketplace.entities.Marketplace;
import com.thomasscott.catalogue.marketplace.repositories.MarketplaceRepository;
import com.thomasscott.catalogue.marketplace.services.MarketplaceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MarketplaceServiceImpl implements MarketplaceService {
    private final MarketplaceRepository marketplaceRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Marketplace> getAllMarketplaces() {
        return marketplaceRepository.findAll();
    }
} 