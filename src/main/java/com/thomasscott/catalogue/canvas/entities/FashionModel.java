package com.thomasscott.catalogue.canvas.entities;

import lombok.*;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.List;

import com.vladmihalcea.hibernate.type.json.JsonBinaryType;
import org.hibernate.annotations.Type;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "fashion_models")
public class FashionModel {
    @Id
    private String fashionModelId;
    private String name;
    private String imageUrl;

    @Type(value = JsonBinaryType.class)
    @Column(columnDefinition = "jsonb")
    private Profile profile;

    @ElementCollection
    @CollectionTable(name = "fashion_model_tags", joinColumns = @JoinColumn(name = "fashion_model_id"))
    @Column(name = "tag_name")
    private List<String> tags;

    private String type;
    private Instant createdAt;
    private Instant updatedAt;
}