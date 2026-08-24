package com.portfolio.api.controllers;

import com.portfolio.api.dtos.ApiResponse;
import com.portfolio.api.models.WorkExperience;
import com.portfolio.api.services.WorkExperienceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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
                    details.setId(id);
                    WorkExperience updated = service.saveWorkExperience(details);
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
}
