package com.portfolio.api.repositories;

import com.portfolio.api.models.TechStack;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TechStackRepository extends JpaRepository<TechStack, Long> {
    Optional<TechStack> findBySlug(String slug);
    boolean existsBySlug(String slug);
    List<TechStack> findAllByOrderByColumnOrderAsc();
    Optional<TechStack> findFirstByColumnOrderLessThanOrderByColumnOrderDesc(Integer columnOrder);
    Optional<TechStack> findFirstByColumnOrderGreaterThanOrderByColumnOrderAsc(Integer columnOrder);
}
