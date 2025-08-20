package com.thomasscott.catalogue.canvas.repositories;

import com.thomasscott.catalogue.canvas.entities.Theme;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ThemeRepository extends JpaRepository<Theme, String> {
} 