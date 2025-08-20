package com.thomasscott.catalogue.core.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = AtLeastOneNotEmptyValidator.class)
@Target({ ElementType.TYPE })
@Retention(RetentionPolicy.RUNTIME)
public @interface AtLeastOneNotEmpty {
    String message() default "Either canvasImageIds or imageIds must be provided";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
} 