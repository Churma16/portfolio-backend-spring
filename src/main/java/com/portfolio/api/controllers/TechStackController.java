package com.portfolio.api.controllers;

import com.portfolio.api.models.TechStack;
import com.portfolio.api.services.TechStackService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tech-stacks")
@RequiredArgsConstructor
public class TechStackController {

    private final TechStackService techStackService;

    @GetMapping
    public ResponseEntity<List<TechStack>> getAllTechStacks() {
        return ResponseEntity.ok(techStackService.getAllTechStacks());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TechStack> getTechStackById(@PathVariable Long id) {
        return techStackService.getTechStackById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<TechStack> createTechStack(@RequestBody TechStack techStack) {
        return ResponseEntity.ok(techStackService.saveTechStack(techStack));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TechStack> updateTechStack(@PathVariable Long id, @RequestBody TechStack techStackDetails) {
        return techStackService.getTechStackById(id)
                .map(existing -> {
                    techStackDetails.setId(id);
                    return ResponseEntity.ok(techStackService.saveTechStack(techStackDetails));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTechStack(@PathVariable Long id) {
        if (techStackService.getTechStackById(id).isPresent()) {
            techStackService.deleteTechStack(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
