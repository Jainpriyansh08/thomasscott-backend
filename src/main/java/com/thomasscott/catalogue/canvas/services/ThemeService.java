package com.thomasscott.catalogue.canvas.services;

import com.thomasscott.catalogue.canvas.entities.Theme;

public interface ThemeService {
    /**
     * Retrieves a theme by its ID, or throws if not found
     * @param themeId the theme ID
     * @return the theme if found
     * @throws IllegalArgumentException if not found
     */
    Theme findById(String themeId);
} 