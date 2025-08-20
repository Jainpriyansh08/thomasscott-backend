package com.thomasscott.catalogue.marketplace.services;

import com.thomasscott.catalogue.marketplace.entities.Marketplace;
import java.util.List;

public interface MarketplaceService {
    /**
     * Get all available marketplaces
     * @return list of all marketplaces
     */
    List<Marketplace> getAllMarketplaces();
} 