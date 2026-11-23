package com.portfolio.api.repositories;

import com.portfolio.api.models.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {
    Optional<Project> findBySlug(String slug);
    boolean existsBySlug(String slug);
    List<Project> findAllByOrderByColumnOrderAsc();
    Optional<Project> findFirstByColumnOrderLessThanOrderByColumnOrderDesc(Integer columnOrder);
    Optional<Project> findFirstByColumnOrderGreaterThanOrderByColumnOrderAsc(Integer columnOrder);
}
