package com.thomasscott.catalogue.marketplace.entities;

import com.thomasscott.catalogue.config.TenantAware;
import lombok.*;
import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;

import com.thomasscott.catalogue.entity.TenantAwareEntity;

import org.hibernate.annotations.GenericGenerator;

import java.time.Instant;

@Entity
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "marketplaces")
@TenantAware
public class Marketplace extends TenantAwareEntity {
    @Id
    @GeneratedValue(generator = "uuid2")
    @GenericGenerator(name = "uuid2", strategy = "uuid2")
    private String marketplaceId;

    private String name;
    private String apiEndpoint;
    private String apiKey;

    @CreatedDate
    private Instant createdAt;

    @LastModifiedDate
    private Instant updatedAt;
}