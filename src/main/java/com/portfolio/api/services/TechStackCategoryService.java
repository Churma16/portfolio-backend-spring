package com.portfolio.api.services;

import com.portfolio.api.models.TechStackCategory;
import com.portfolio.api.repositories.TechStackCategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TechStackCategoryService {

    private final TechStackCategoryRepository repository;

    public List<TechStackCategory> getAllTechStackCategories() {
        return repository.findAll();
    }

    public Optional<TechStackCategory> getTechStackCategoryById(Long id) {
        return repository.findById(id);
    }

    public TechStackCategory saveTechStackCategory(TechStackCategory category) {
        return repository.save(category);
    }

    public void deleteTechStackCategory(Long id) {
        repository.deleteById(id);
    }
}
