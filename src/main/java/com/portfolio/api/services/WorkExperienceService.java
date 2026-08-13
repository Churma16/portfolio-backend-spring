package com.portfolio.api.services;

import com.portfolio.api.models.WorkExperience;
import com.portfolio.api.repositories.WorkExperienceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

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
}
