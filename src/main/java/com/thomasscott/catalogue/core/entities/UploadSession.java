package com.thomasscott.catalogue.core.entities;

import com.thomasscott.catalogue.config.TenantAware;
import com.thomasscott.catalogue.core.enums.Article;
import com.thomasscott.catalogue.core.enums.Brand;
import com.thomasscott.catalogue.core.enums.Gender;
import com.thomasscott.catalogue.entity.TenantAwareEntity;
import lombok.*;
import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;

@Entity
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "upload_sessions")
@EntityListeners(AuditingEntityListener.class)
@TenantAware
public class UploadSession extends TenantAwareEntity {
    @Id
    private String uploadSessionId;

    @Column(name = "user_id")
    private String userId;

    @Column(name = "file_name")
    private String fileName;

    @Column(name = "s3_key")
    private String s3Key;

    @Enumerated(EnumType.STRING)
    private Status status;

    @CreatedDate
    private Instant createdAt;

    @LastModifiedDate
    private Instant updatedAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "gender")
    private Gender gender;

    @Enumerated(EnumType.STRING)
    @Column(name = "brand")
    private Brand brand;

    @Enumerated(EnumType.STRING)
    @Column(name = "article")
    private Article article;

  

    public enum Status { PENDING, UPLOADED_ZIP, PROCESSED, FAILED }
}