package com.thomasscott.catalogue.core.dtos.request;

import com.thomasscott.catalogue.core.enums.Article;
import com.thomasscott.catalogue.core.enums.Brand;
import com.thomasscott.catalogue.core.enums.Gender;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record GeneratePresignedUrlRequest(
    @NotNull(message = "File name is required")
    @Pattern(regexp = "^[\\w\\-. ]+\\.zip$", message = "Invalid file name format. Only .zip files are allowed")
    String fileName,
    
    @NotNull(message = "Brand is required")
    Brand brand,
    
    @NotNull(message = "Article is required")
    Article article,
    
    @NotNull(message = "Gender is required")
    Gender gender
) {} 