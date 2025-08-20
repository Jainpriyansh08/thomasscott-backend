package com.thomasscott.catalogue.canvas.dtos;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class CanvasJobInitiateRequestValidator implements ConstraintValidator<ValidCanvasJobInitiateRequest, CanvasJobInitiateRequest> {
    @Override
    public boolean isValid(CanvasJobInitiateRequest value, ConstraintValidatorContext context) {
        if (value == null) return true; // Let @NotNull handle nulls
        boolean hasLocation = value.getLocationId() != null && !value.getLocationId().isBlank();
        boolean hasFashionModel = value.getFashionModelId() != null && !value.getFashionModelId().isBlank();
        boolean hasTheme = value.getThemeId() != null && !value.getThemeId().isBlank();
        return hasLocation || hasFashionModel || hasTheme;
    }
} 