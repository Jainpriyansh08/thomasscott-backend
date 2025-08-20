package com.thomasscott.catalogue.canvas.entities;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder    
public class Profile {
    private String nationality;
    private String priceDescription;
    private String style;
} 