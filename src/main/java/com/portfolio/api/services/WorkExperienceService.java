package com.portfolio.api.services;

import com.portfolio.api.models.WorkExperience;
import com.portfolio.api.repositories.WorkExperienceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class WorkExperienceService {

    private final WorkExperienceRepository repository;

    public List<WorkExperience> getAllWorkExperiences() {
        return repository.findAllByOrderByColumnOrderAsc();
    }

    public Optional<WorkExperience> getWorkExperienceById(Long id) {
        return repository.findById(id);
    }

    public WorkExperience saveWorkExperience(WorkExperience workExperience) {
        return repository.save(workExperience);
    }

    public void deleteWorkExperience(Long id) {
        repository.deleteById(id);
    }

    @Transactional
    public boolean reorderWorkExperience(Long id, String direction) {
        Optional<WorkExperience> opt = repository.findById(id);
        if (opt.isEmpty()) {
            return false;
        }
        WorkExperience current = opt.get();
        if (current.getColumnOrder() == null) {
            current.setColumnOrder(1);
        }

        Optional<WorkExperience> adjacentOpt = Optional.empty();
        if ("up".equalsIgnoreCase(direction)) {
            adjacentOpt = repository.findFirstByColumnOrderLessThanOrderByColumnOrderDesc(current.getColumnOrder());
        } else if ("down".equalsIgnoreCase(direction)) {
            adjacentOpt = repository.findFirstByColumnOrderGreaterThanOrderByColumnOrderAsc(current.getColumnOrder());
        } else {
            throw new IllegalArgumentException("Invalid direction: " + direction + ". Must be 'up' or 'down'.");
        }

        if (adjacentOpt.isPresent()) {
            WorkExperience adjacent = adjacentOpt.get();
            Integer tempOrder = current.getColumnOrder();
            current.setColumnOrder(adjacent.getColumnOrder());
            adjacent.setColumnOrder(tempOrder);
            repository.save(current);
            repository.save(adjacent);
        }
        return true;
    }
}
