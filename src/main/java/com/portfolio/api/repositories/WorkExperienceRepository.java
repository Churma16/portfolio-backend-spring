package com.portfolio.api.repositories;

import com.portfolio.api.models.WorkExperience;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WorkExperienceRepository extends JpaRepository<WorkExperience, Long> {
    List<WorkExperience> findAllByOrderByColumnOrderAsc();
    Optional<WorkExperience> findFirstByColumnOrderLessThanOrderByColumnOrderDesc(Integer columnOrder);
    Optional<WorkExperience> findFirstByColumnOrderGreaterThanOrderByColumnOrderAsc(Integer columnOrder);
}
