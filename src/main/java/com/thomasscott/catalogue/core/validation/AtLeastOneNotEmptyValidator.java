package com.thomasscott.catalogue.core.validation;

import com.thomasscott.catalogue.core.dtos.request.SelectImagesRequest;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class AtLeastOneNotEmptyValidator implements ConstraintValidator<AtLeastOneNotEmpty, SelectImagesRequest> {
    @Override
    public boolean isValid(SelectImagesRequest value, ConstraintValidatorContext context) {
        if (value == null) return false;
        boolean canvasEmpty = value.canvasImageIds() == null || value.canvasImageIds().isEmpty();
        boolean imageEmpty = value.imageIds() == null || value.imageIds().isEmpty();
        return !(canvasEmpty && imageEmpty);
    }
} 