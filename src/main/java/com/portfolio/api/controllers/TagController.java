package com.portfolio.api.controllers;

import com.portfolio.api.dtos.ApiResponse;
import com.portfolio.api.models.Tag;
import com.portfolio.api.services.TagService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tags")
@RequiredArgsConstructor
public class TagController {

    private final TagService tagService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<Tag>>> getAllTags() {
        List<Tag> list = tagService.getAllTags();
        return ResponseEntity.ok(ApiResponse.successWithCount(
                200,
                "Tags retrieved successfully",
                list,
                list.size()
        ));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Tag>> getTagById(@PathVariable Long id) {
        return tagService.getTagById(id)
                .map(tag -> ResponseEntity.ok(ApiResponse.success(200, "Tag retrieved successfully", tag)))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error(404, "Tag not found")));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Tag>> createTag(@RequestBody Tag tag) {
        Tag saved = tagService.saveTag(tag);
        return ResponseEntity.ok(ApiResponse.success(200, "Tag created successfully", saved));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Tag>> updateTag(@PathVariable Long id, @RequestBody Tag tagDetails) {
        return tagService.getTagById(id)
                .map(existing -> {
                    tagDetails.setId(id);
                    Tag updated = tagService.saveTag(tagDetails);
                    return ResponseEntity.ok(ApiResponse.success(200, "Tag updated successfully", updated));
                })
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error(404, "Tag not found")));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteTag(@PathVariable Long id) {
        if (tagService.getTagById(id).isPresent()) {
            tagService.deleteTag(id);
            return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error(404, "Tag not found"));
    }
}
