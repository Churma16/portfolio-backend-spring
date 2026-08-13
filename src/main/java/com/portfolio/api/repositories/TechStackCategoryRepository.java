package com.portfolio.api.repositories;

import com.portfolio.api.models.TechStackCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TechStackCategoryRepository extends JpaRepository<TechStackCategory, Long> {
    Optional<TechStackCategory> findBySlug(String slug);
    boolean existsBySlug(String slug);
}
