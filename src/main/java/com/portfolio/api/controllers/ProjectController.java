package com.portfolio.api.controllers;

import com.portfolio.api.dtos.ApiResponse;
import com.portfolio.api.models.Project;
import com.portfolio.api.services.ProjectService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projectService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<Project>>> getAllProjects() {
        List<Project> projects = projectService.getAllProjects();
        return ResponseEntity.ok(ApiResponse.successWithCount(
                200,
                "Projects retrieved successfully",
                projects,
                projects.size()
        ));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Project>> getProjectById(@PathVariable String id) {
        try {
            Long numericId = Long.parseLong(id);
            return projectService.getProjectById(numericId)
                    .map(project -> ResponseEntity.ok(ApiResponse.success(200, "Project retrieved successfully", project)))
                    .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                            .body(ApiResponse.error(404, "Project not found")));
        } catch (NumberFormatException e) {
            return projectService.getProjectBySlug(id)
                    .map(project -> ResponseEntity.ok(ApiResponse.success(200, "Project retrieved successfully", project)))
                    .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                            .body(ApiResponse.error(404, "Project not found")));
        }
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Project>> createProject(@RequestBody Project project) {
        Project savedProject = projectService.saveProject(project);
        return ResponseEntity.ok(ApiResponse.success(200, "Project created successfully", savedProject));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Project>> updateProject(@PathVariable Long id, @RequestBody Project projectDetails) {
        return projectService.getProjectById(id)
                .map(existingProject -> {
                    if (projectDetails.getTitle() != null) {
                        existingProject.setTitle(projectDetails.getTitle());
                    }
                    if (projectDetails.getSlug() != null) {
                        existingProject.setSlug(projectDetails.getSlug());
                    }
                    if (projectDetails.getThumbnail() != null) {
                        existingProject.setThumbnail(projectDetails.getThumbnail());
                    }
                    if (projectDetails.getContent() != null) {
                        existingProject.setContent(projectDetails.getContent());
                    }
                    if (projectDetails.getDemoUrl() != null) {
                        existingProject.setDemoUrl(projectDetails.getDemoUrl());
                    }
                    if (projectDetails.getRepoUrl() != null) {
                        existingProject.setRepoUrl(projectDetails.getRepoUrl());
                    }
                    if (projectDetails.getIsFeatured() != null) {
                        existingProject.setIsFeatured(projectDetails.getIsFeatured());
                    }
                    if (projectDetails.getPublishedAt() != null) {
                        existingProject.setPublishedAt(projectDetails.getPublishedAt());
                    }
                    if (projectDetails.getColumnOrder() != null) {
                        existingProject.setColumnOrder(projectDetails.getColumnOrder());
                    }
                    if (projectDetails.getCategory() != null) {
                        existingProject.setCategory(projectDetails.getCategory());
                    }
                    if (projectDetails.getTechStacks() != null && !projectDetails.getTechStacks().isEmpty()) {
                        existingProject.setTechStacks(projectDetails.getTechStacks());
                    }
                    if (projectDetails.getTags() != null && !projectDetails.getTags().isEmpty()) {
                        existingProject.setTags(projectDetails.getTags());
                    }
                    Project updated = projectService.saveProject(existingProject);
                    return ResponseEntity.ok(ApiResponse.success(200, "Project updated successfully", updated));
                })
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error(404, "Project not found")));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteProject(@PathVariable Long id) {
        if (projectService.getProjectById(id).isPresent()) {
            projectService.deleteProject(id);
            return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error(404, "Project not found"));
    }

    @PostMapping("/{id}/reorder")
    public ResponseEntity<ApiResponse<Void>> reorderProject(@PathVariable Long id, @RequestBody(required = false) Map<String, String> payload) {
        if (payload == null || !payload.containsKey("direction") || payload.get("direction") == null || payload.get("direction").isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(400, "Direction is required"));
        }
        String direction = payload.get("direction");
        if (!"up".equalsIgnoreCase(direction) && !"down".equalsIgnoreCase(direction)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(400, "Invalid direction. Must be 'up' or 'down'"));
        }
        if (projectService.getProjectById(id).isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(404, "Project not found"));
        }
        projectService.reorderProject(id, direction);
        return ResponseEntity.ok(ApiResponse.success(200, "Project reordered successfully", null));
    }
}
