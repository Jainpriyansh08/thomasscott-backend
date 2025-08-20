package com.thomasscott.catalogue.canvas.repositories;

import com.thomasscott.catalogue.canvas.entities.Location;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

@Repository
public interface LocationRepository extends JpaRepository<Location, String> {
    @Query("SELECT DISTINCT t FROM Location l JOIN l.tags t")
    List<String> findDistinctTags();
    
    @Query("SELECT l FROM Location l WHERE EXISTS (SELECT 1 FROM l.tags t WHERE t IN :tags)")
    Page<Location> findByTagsIn(@Param("tags") List<String> tags, Pageable pageable);
    
    @Query("SELECT COUNT(l) FROM Location l WHERE EXISTS (SELECT 1 FROM l.tags t WHERE t IN :tags)")
    long countByTagsIn(@Param("tags") List<String> tags);
} 