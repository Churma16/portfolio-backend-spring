package com.portfolio.api.controllers;

import com.portfolio.api.models.TechStackCategory;
import com.portfolio.api.services.TechStackCategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tech-stack-categories")
@RequiredArgsConstructor
public class TechStackCategoryController {

    private final TechStackCategoryService service;

    @GetMapping
    public ResponseEntity<List<TechStackCategory>> getAllTechStackCategories() {
        return ResponseEntity.ok(service.getAllTechStackCategories());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TechStackCategory> getTechStackCategoryById(@PathVariable Long id) {
        return service.getTechStackCategoryById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<TechStackCategory> createTechStackCategory(@RequestBody TechStackCategory category) {
        return ResponseEntity.ok(service.saveTechStackCategory(category));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TechStackCategory> updateTechStackCategory(@PathVariable Long id, @RequestBody TechStackCategory categoryDetails) {
        return service.getTechStackCategoryById(id)
                .map(existing -> {
                    categoryDetails.setId(id);
                    return ResponseEntity.ok(service.saveTechStackCategory(categoryDetails));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTechStackCategory(@PathVariable Long id) {
        if (service.getTechStackCategoryById(id).isPresent()) {
            service.deleteTechStackCategory(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
