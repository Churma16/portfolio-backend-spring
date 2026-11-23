package com.portfolio.api.controllers;

import com.portfolio.api.dtos.ApiResponse;
import com.portfolio.api.models.TechStack;
import com.portfolio.api.services.TechStackService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/tech-stacks")
@RequiredArgsConstructor
public class TechStackController {

    private final TechStackService techStackService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<TechStack>>> getAllTechStacks() {
        List<TechStack> list = techStackService.getAllTechStacks();
        return ResponseEntity.ok(ApiResponse.successWithCount(
                200,
                "Tech stacks retrieved successfully",
                list,
                list.size()
        ));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TechStack>> getTechStackById(@PathVariable Long id) {
        return techStackService.getTechStackById(id)
                .map(ts -> ResponseEntity.ok(ApiResponse.success(200, "Tech stack retrieved successfully", ts)))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error(404, "Tech stack not found")));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<TechStack>> createTechStack(@RequestBody TechStack techStack) {
        TechStack saved = techStackService.saveTechStack(techStack);
        return ResponseEntity.ok(ApiResponse.success(200, "Tech stack created successfully", saved));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<TechStack>> updateTechStack(@PathVariable Long id, @RequestBody TechStack techStackDetails) {
        return techStackService.getTechStackById(id)
                .map(existing -> {
                    techStackDetails.setId(id);
                    TechStack updated = techStackService.saveTechStack(techStackDetails);
                    return ResponseEntity.ok(ApiResponse.success(200, "Tech stack updated successfully", updated));
                })
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error(404, "Tech stack not found")));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteTechStack(@PathVariable Long id) {
        if (techStackService.getTechStackById(id).isPresent()) {
            techStackService.deleteTechStack(id);
            return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error(404, "Tech stack not found"));
    }

    @PostMapping("/{id}/reorder")
    public ResponseEntity<ApiResponse<Void>> reorderTechStack(@PathVariable Long id, @RequestBody(required = false) Map<String, String> payload) {
        if (payload == null || !payload.containsKey("direction") || payload.get("direction") == null || payload.get("direction").isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(400, "Direction is required"));
        }
        String direction = payload.get("direction");
        if (!"up".equalsIgnoreCase(direction) && !"down".equalsIgnoreCase(direction)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(400, "Invalid direction. Must be 'up' or 'down'"));
        }
        if (techStackService.getTechStackById(id).isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(404, "Tech stack not found"));
        }
        techStackService.reorderTechStack(id, direction);
        return ResponseEntity.ok(ApiResponse.success(200, "Tech stack reordered successfully", null));
    }
}
