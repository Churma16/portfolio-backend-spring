package com.portfolio.api.controllers;

import com.portfolio.api.dtos.ApiResponse;
import com.portfolio.api.models.TechStackCategory;
import com.portfolio.api.services.TechStackCategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tech-stack-categories")
@RequiredArgsConstructor
public class TechStackCategoryController {

    private final TechStackCategoryService service;

    @GetMapping
    public ResponseEntity<ApiResponse<List<TechStackCategory>>> getAllTechStackCategories() {
        List<TechStackCategory> list = service.getAllTechStackCategories();
        return ResponseEntity.ok(ApiResponse.successWithCount(
                200,
                "Tech stack categories retrieved successfully",
                list,
                list.size()
        ));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TechStackCategory>> getTechStackCategoryById(@PathVariable Long id) {
        return service.getTechStackCategoryById(id)
                .map(cat -> ResponseEntity.ok(ApiResponse.success(200, "Tech stack category retrieved successfully", cat)))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error(404, "Tech stack category not found")));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<TechStackCategory>> createTechStackCategory(@RequestBody TechStackCategory category) {
        TechStackCategory saved = service.saveTechStackCategory(category);
        return ResponseEntity.ok(ApiResponse.success(200, "Tech stack category created successfully", saved));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<TechStackCategory>> updateTechStackCategory(@PathVariable Long id, @RequestBody TechStackCategory categoryDetails) {
        return service.getTechStackCategoryById(id)
                .map(existing -> {
                    categoryDetails.setId(id);
                    TechStackCategory updated = service.saveTechStackCategory(categoryDetails);
                    return ResponseEntity.ok(ApiResponse.success(200, "Tech stack category updated successfully", updated));
                })
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error(404, "Tech stack category not found")));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteTechStackCategory(@PathVariable Long id) {
        if (service.getTechStackCategoryById(id).isPresent()) {
            service.deleteTechStackCategory(id);
            return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error(404, "Tech stack category not found"));
    }
}
