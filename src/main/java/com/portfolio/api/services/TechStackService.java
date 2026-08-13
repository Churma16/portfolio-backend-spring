package com.portfolio.api.services;

import com.portfolio.api.models.TechStack;
import com.portfolio.api.repositories.TechStackRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TechStackService {

    private final TechStackRepository techStackRepository;

    public List<TechStack> getAllTechStacks() {
        return techStackRepository.findAllByOrderByColumnOrderAsc();
    }

    public Optional<TechStack> getTechStackById(Long id) {
        return techStackRepository.findById(id);
    }

    public TechStack saveTechStack(TechStack techStack) {
        return techStackRepository.save(techStack);
    }

    public void deleteTechStack(Long id) {
        techStackRepository.deleteById(id);
    }
}
