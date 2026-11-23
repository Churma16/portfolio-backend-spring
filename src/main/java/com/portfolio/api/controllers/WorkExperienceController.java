package com.portfolio.api.controllers;

import com.portfolio.api.dtos.ApiResponse;
import com.portfolio.api.models.WorkExperience;
import com.portfolio.api.services.WorkExperienceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/work-experiences")
@RequiredArgsConstructor
public class WorkExperienceController {

    private final WorkExperienceService service;

    @GetMapping
    public ResponseEntity<ApiResponse<List<WorkExperience>>> getAllWorkExperiences() {
        List<WorkExperience> list = service.getAllWorkExperiences();
        return ResponseEntity.ok(ApiResponse.successWithCount(
                200,
                "Work experiences retrieved successfully",
                list,
                list.size()
        ));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<WorkExperience>> getWorkExperienceById(@PathVariable Long id) {
        return service.getWorkExperienceById(id)
                .map(exp -> ResponseEntity.ok(ApiResponse.success(200, "Work experience retrieved successfully", exp)))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error(404, "Work experience not found")));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<WorkExperience>> createWorkExperience(@RequestBody WorkExperience workExperience) {
        WorkExperience saved = service.saveWorkExperience(workExperience);
        return ResponseEntity.ok(ApiResponse.success(200, "Work experience created successfully", saved));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<WorkExperience>> updateWorkExperience(@PathVariable Long id, @RequestBody WorkExperience details) {
        return service.getWorkExperienceById(id)
                .map(existing -> {
                    if (details.getCompany() != null) {
                        existing.setCompany(details.getCompany());
                    }
                    if (details.getPosition() != null) {
                        existing.setPosition(details.getPosition());
                    }
                    if (details.getLocation() != null) {
                        existing.setLocation(details.getLocation());
                    }
                    if (details.getStartDate() != null) {
                        existing.setStartDate(details.getStartDate());
                    }
                    if (details.getEndDate() != null) {
                        existing.setEndDate(details.getEndDate());
                    }
                    if (details.getIsCurrent() != null) {
                        existing.setIsCurrent(details.getIsCurrent());
                    }
                    if (details.getDescription() != null) {
                        existing.setDescription(details.getDescription());
                    }
                    if (details.getColumnOrder() != null) {
                        existing.setColumnOrder(details.getColumnOrder());
                    }
                    if (details.getAchievements() != null) {
                        existing.setAchievements(details.getAchievements());
                    }
                    if (details.getTechStacks() != null && !details.getTechStacks().isEmpty()) {
                        existing.setTechStacks(details.getTechStacks());
                    }
                    if (details.getTags() != null && !details.getTags().isEmpty()) {
                        existing.setTags(details.getTags());
                    }
                    WorkExperience updated = service.saveWorkExperience(existing);
                    return ResponseEntity.ok(ApiResponse.success(200, "Work experience updated successfully", updated));
                })
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error(404, "Work experience not found")));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteWorkExperience(@PathVariable Long id) {
        if (service.getWorkExperienceById(id).isPresent()) {
            service.deleteWorkExperience(id);
            return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error(404, "Work experience not found"));
    }

    @PostMapping("/{id}/reorder")
    public ResponseEntity<ApiResponse<Void>> reorderWorkExperience(@PathVariable Long id, @RequestBody(required = false) Map<String, String> payload) {
        if (payload == null || !payload.containsKey("direction") || payload.get("direction") == null || payload.get("direction").isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(400, "Direction is required"));
        }
        String direction = payload.get("direction");
        if (!"up".equalsIgnoreCase(direction) && !"down".equalsIgnoreCase(direction)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(400, "Invalid direction. Must be 'up' or 'down'"));
        }
        if (service.getWorkExperienceById(id).isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(404, "Work experience not found"));
        }
        service.reorderWorkExperience(id, direction);
        return ResponseEntity.ok(ApiResponse.success(200, "Work experience reordered successfully", null));
    }
}
