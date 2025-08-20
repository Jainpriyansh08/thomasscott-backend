package com.thomasscott.catalogue.canvas.services.impl;

import com.thomasscott.catalogue.canvas.entities.Theme;
import com.thomasscott.catalogue.canvas.repositories.ThemeRepository;
import com.thomasscott.catalogue.canvas.services.ThemeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class ThemeServiceImpl implements ThemeService {
    private final ThemeRepository themeRepository;

    @Override
    public Theme findById(String themeId) {
        log.debug("Finding theme by id: {}", themeId);
        return themeRepository.findById(themeId)
                .orElseThrow(() -> new IllegalArgumentException("Theme not found with id: " + themeId));
    }
} 