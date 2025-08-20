package com.thomasscott.catalogue.core.filter;

import com.thomasscott.catalogue.core.dtos.ImageDTO;

public interface ImageFilterStrategy {
    boolean shouldKeep(ImageDTO image);
} 