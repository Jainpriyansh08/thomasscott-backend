package com.thomasscott.catalogue.canvas.repositories;

import com.thomasscott.catalogue.canvas.entities.FashionModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

@Repository
public interface FashionModelRepository extends JpaRepository<FashionModel, String> {
   @Query("SELECT DISTINCT t FROM FashionModel f JOIN f.tags t")
   List<String> findDistinctTags();
   Page<FashionModel> findByTagsIn(List<String> tags, Pageable pageable);
} 