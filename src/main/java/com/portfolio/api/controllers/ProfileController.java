package com.portfolio.api.controllers;

import com.portfolio.api.dtos.ApiResponse;
import com.portfolio.api.models.Profile;
import com.portfolio.api.services.ProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/profiles")
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService profileService;

    @GetMapping
    public ResponseEntity<ApiResponse<Profile>> getAllProfiles() {
        List<Profile> profiles = profileService.getAllProfiles();
        if (profiles.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(404, "Profile not found"));
        }
        return ResponseEntity.ok(ApiResponse.success(
                200,
                "Profile retrieved successfully",
                profiles.get(0)
        ));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Profile>> getProfileById(@PathVariable String id) {
        try {
            Long numericId = Long.parseLong(id);
            return profileService.getProfileById(numericId)
                    .or(() -> profileService.getProfileByUserId(numericId))
                    .map(profile -> ResponseEntity.ok(ApiResponse.success(200, "Profile retrieved successfully", profile)))
                    .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                            .body(ApiResponse.error(404, "Profile not found")));
        } catch (NumberFormatException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(400, "Invalid profile ID format"));
        }
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Profile>> createProfile(@RequestBody Profile profile) {
        Profile savedProfile = profileService.saveProfile(profile);
        return ResponseEntity.ok(ApiResponse.success(200, "Profile created successfully", savedProfile));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Profile>> updateProfile(@PathVariable Long id, @RequestBody Profile profileDetails) {
        return profileService.getProfileById(id)
                .map(existing -> {
                    profileDetails.setId(id);
                    Profile updated = profileService.saveProfile(profileDetails);
                    return ResponseEntity.ok(ApiResponse.success(200, "Profile updated successfully", updated));
                })
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error(404, "Profile not found")));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteProfile(@PathVariable Long id) {
        if (profileService.getProfileById(id).isPresent()) {
            profileService.deleteProfile(id);
            return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error(404, "Profile not found"));
    }
}
