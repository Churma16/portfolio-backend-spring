package com.portfolio.api.services;

import com.portfolio.api.models.Project;
import com.portfolio.api.repositories.ProjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProjectService {

    private final ProjectRepository projectRepository;

    public List<Project> getAllProjects() {
        return projectRepository.findAllByOrderByColumnOrderAsc();
    }

    public Optional<Project> getProjectById(Long id) {
        return projectRepository.findById(id);
    }

    public Optional<Project> getProjectBySlug(String slug) {
        return projectRepository.findBySlug(slug);
    }

    public Project saveProject(Project project) {
        return projectRepository.save(project);
    }

    public void deleteProject(Long id) {
        projectRepository.deleteById(id);
    }

    @Transactional
    public boolean reorderProject(Long id, String direction) {
        Optional<Project> projectOpt = projectRepository.findById(id);
        if (projectOpt.isEmpty()) {
            return false;
        }
        Project current = projectOpt.get();
        if (current.getColumnOrder() == null) {
            current.setColumnOrder(1);
        }

        Optional<Project> adjacentOpt = Optional.empty();
        if ("up".equalsIgnoreCase(direction)) {
            adjacentOpt = projectRepository.findFirstByColumnOrderLessThanOrderByColumnOrderDesc(current.getColumnOrder());
        } else if ("down".equalsIgnoreCase(direction)) {
            adjacentOpt = projectRepository.findFirstByColumnOrderGreaterThanOrderByColumnOrderAsc(current.getColumnOrder());
        } else {
            throw new IllegalArgumentException("Invalid direction: " + direction + ". Must be 'up' or 'down'.");
        }

        if (adjacentOpt.isPresent()) {
            Project adjacent = adjacentOpt.get();
            Integer tempOrder = current.getColumnOrder();
            current.setColumnOrder(adjacent.getColumnOrder());
            adjacent.setColumnOrder(tempOrder);
            projectRepository.save(current);
            projectRepository.save(adjacent);
        }
        return true;
    }
}
