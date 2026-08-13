package com.portfolio.api.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.portfolio.api.models.Profile;
import com.portfolio.api.models.User;
import com.portfolio.api.repositories.ProfileRepository;
import com.portfolio.api.repositories.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ProfileControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProfileRepository profileRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private User sampleUser;

    @BeforeEach
    void setUp() {
        profileRepository.deleteAll();
        userRepository.deleteAll();

        sampleUser = userRepository.save(User.builder()
                .email("developer@portfolio.com")
                .password("password123")
                .build());
    }

    @Test
    @DisplayName("GET /profiles - Should return list of profiles from DB")
    void testGetAllProfiles() throws Exception {
        Profile profile = Profile.builder()
                .user(sampleUser)
                .name("John Doe")
                .role("Full Stack Developer")
                .isHireable(true)
                .build();
        profileRepository.save(profile);

        mockMvc.perform(get("/profiles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name", is("John Doe")))
                .andExpect(jsonPath("$[0].role", is("Full Stack Developer")));
    }

    @Test
    @DisplayName("GET /profiles/{id} - Should return profile from DB by profile ID")
    void testGetProfileByIdFound() throws Exception {
        Profile profile = Profile.builder()
                .user(sampleUser)
                .name("John Doe")
                .role("Backend Engineer")
                .build();
        Profile savedProfile = profileRepository.save(profile);

        mockMvc.perform(get("/profiles/" + savedProfile.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(savedProfile.getId().intValue())))
                .andExpect(jsonPath("$.name", is("John Doe")));
    }

    @Test
    @DisplayName("GET /profiles/{id} - Should return profile from DB by User ID fallback")
    void testGetProfileByUserIdFallback() throws Exception {
        Profile profile = Profile.builder()
                .user(sampleUser)
                .name("Jane Developer")
                .role("Software Architect")
                .build();
        profileRepository.save(profile);

        mockMvc.perform(get("/profiles/" + sampleUser.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Jane Developer")));
    }

    @Test
    @DisplayName("GET /profiles/{id} - Should return 400 Bad Request when ID is not a number")
    void testGetProfileInvalidIdFormat() throws Exception {
        mockMvc.perform(get("/profiles/invalid-id"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    @DisplayName("POST /profiles - Should save and return new profile when authenticated")
    void testCreateProfileSuccess() throws Exception {
        Profile newProfile = Profile.builder()
                .user(sampleUser)
                .name("New Member")
                .role("Frontend Developer")
                .isHireable(true)
                .build();

        mockMvc.perform(post("/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newProfile)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.name", is("New Member")));
    }

    @Test
    @DisplayName("POST /profiles - Should return 403 Forbidden when unauthenticated")
    void testCreateProfileUnauthenticated() throws Exception {
        Profile newProfile = Profile.builder()
                .user(sampleUser)
                .name("Unauthorized Profile")
                .build();

        mockMvc.perform(post("/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newProfile)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser
    @DisplayName("PUT /profiles/{id} - Should update existing profile in DB when authenticated")
    void testUpdateProfileSuccess() throws Exception {
        Profile profile = Profile.builder()
                .user(sampleUser)
                .name("Original Name")
                .role("Junior Developer")
                .build();
        Profile savedProfile = profileRepository.save(profile);

        Profile updateRequest = Profile.builder()
                .user(sampleUser)
                .name("Updated Name")
                .role("Senior Developer")
                .build();

        mockMvc.perform(put("/profiles/" + savedProfile.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Updated Name")))
                .andExpect(jsonPath("$.role", is("Senior Developer")));
    }

    @Test
    @WithMockUser
    @DisplayName("DELETE /profiles/{id} - Should delete profile from DB when authenticated")
    void testDeleteProfileSuccess() throws Exception {
        Profile profile = Profile.builder()
                .user(sampleUser)
                .name("Temporary Profile")
                .build();
        Profile savedProfile = profileRepository.save(profile);

        mockMvc.perform(delete("/profiles/" + savedProfile.getId()))
                .andExpect(status().isNoContent());

        assertTrue(profileRepository.findById(savedProfile.getId()).isEmpty());
    }
}
