package com.thomasscott.catalogue.marketplace.repositories;

import com.thomasscott.catalogue.marketplace.entities.Marketplace;
import com.thomasscott.catalogue.core.repositories.TenantAwareRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MarketplaceRepository extends TenantAwareRepository<Marketplace, String> {
} 