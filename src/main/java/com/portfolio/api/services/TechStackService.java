package com.portfolio.api.services;

import com.portfolio.api.models.TechStack;
import com.portfolio.api.repositories.TechStackRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    @Transactional
    public boolean reorderTechStack(Long id, String direction) {
        Optional<TechStack> opt = techStackRepository.findById(id);
        if (opt.isEmpty()) {
            return false;
        }
        TechStack current = opt.get();
        if (current.getColumnOrder() == null) {
            current.setColumnOrder(1);
        }

        Optional<TechStack> adjacentOpt = Optional.empty();
        if ("up".equalsIgnoreCase(direction)) {
            adjacentOpt = techStackRepository.findFirstByColumnOrderLessThanOrderByColumnOrderDesc(current.getColumnOrder());
        } else if ("down".equalsIgnoreCase(direction)) {
            adjacentOpt = techStackRepository.findFirstByColumnOrderGreaterThanOrderByColumnOrderAsc(current.getColumnOrder());
        } else {
            throw new IllegalArgumentException("Invalid direction: " + direction + ". Must be 'up' or 'down'.");
        }

        if (adjacentOpt.isPresent()) {
            TechStack adjacent = adjacentOpt.get();
            Integer tempOrder = current.getColumnOrder();
            current.setColumnOrder(adjacent.getColumnOrder());
            adjacent.setColumnOrder(tempOrder);
            techStackRepository.save(current);
            techStackRepository.save(adjacent);
        }
        return true;
    }
}
