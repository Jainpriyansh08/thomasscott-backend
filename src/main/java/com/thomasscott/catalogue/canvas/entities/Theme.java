package com.thomasscott.catalogue.canvas.entities;

import com.thomasscott.catalogue.security.entities.User;
import lombok.*;
import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;

import java.time.Instant;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "themes")
public class Theme {
    @Id
    private String themeId;

    @ManyToOne
    @JoinColumn(name = "locationId", referencedColumnName = "locationId")
    private Location location;

    @ManyToOne
    @JoinColumn(name = "fashionModelId", referencedColumnName = "fashionModelId")
    private FashionModel fashionModel;

    @ManyToOne
    @JoinColumn(name = "createdBy", referencedColumnName = "userId")
    private User createdBy;

    @CreatedDate
    private Instant createdAt;

    @LastModifiedDate
    private Instant updatedAt;

    private String themeName;
}