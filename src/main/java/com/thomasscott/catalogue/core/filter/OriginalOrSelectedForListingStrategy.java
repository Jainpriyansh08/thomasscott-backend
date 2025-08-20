package com.thomasscott.catalogue.core.filter;

import com.thomasscott.catalogue.core.dtos.ImageDTO;
import org.springframework.stereotype.Component;

@Component
public class OriginalOrSelectedForListingStrategy implements ImageFilterStrategy {
    @Override
    public boolean shouldKeep(ImageDTO image) {
        return Boolean.FALSE.equals(image.getAiGenerated()) || Boolean.TRUE.equals(image.getSelectedForListing());
    }
} 