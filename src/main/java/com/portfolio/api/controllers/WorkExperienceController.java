package com.portfolio.api.controllers;

import com.portfolio.api.models.WorkExperience;
import com.portfolio.api.services.WorkExperienceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/work-experiences")
@RequiredArgsConstructor
public class WorkExperienceController {

    private final WorkExperienceService service;

    @GetMapping
    public ResponseEntity<List<WorkExperience>> getAllWorkExperiences() {
        return ResponseEntity.ok(service.getAllWorkExperiences());
    }

    @GetMapping("/{id}")
    public ResponseEntity<WorkExperience> getWorkExperienceById(@PathVariable Long id) {
        return service.getWorkExperienceById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<WorkExperience> createWorkExperience(@RequestBody WorkExperience workExperience) {
        return ResponseEntity.ok(service.saveWorkExperience(workExperience));
    }

    @PutMapping("/{id}")
    public ResponseEntity<WorkExperience> updateWorkExperience(@PathVariable Long id, @RequestBody WorkExperience details) {
        return service.getWorkExperienceById(id)
                .map(existing -> {
                    details.setId(id);
                    return ResponseEntity.ok(service.saveWorkExperience(details));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteWorkExperience(@PathVariable Long id) {
        if (service.getWorkExperienceById(id).isPresent()) {
            service.deleteWorkExperience(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
