package com.thomasscott.catalogue.canvas.dtos;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = CanvasJobInitiateRequestValidator.class)
@Target({ ElementType.TYPE })
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidCanvasJobInitiateRequest {
    String message() default "Either locationId and/or fashionModelId must be present, or themeId must be present.";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
} 