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
    @DisplayName("GET /profiles - Should return single profile inside data object with snake_case keys")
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
                .andExpect(jsonPath("$.meta.code", is(200)))
                .andExpect(jsonPath("$.meta.status", is("success")))
                .andExpect(jsonPath("$.data.name", is("John Doe")))
                .andExpect(jsonPath("$.data.role", is("Full Stack Developer")))
                .andExpect(jsonPath("$.data.is_hireable", is(true)))
                .andExpect(jsonPath("$.data.user_id", is(sampleUser.getId().intValue())));
    }

    @Test
    @DisplayName("GET /profiles - Should return 404 when no profile exists")
    void testGetAllProfilesNotFound() throws Exception {
        mockMvc.perform(get("/profiles"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.meta.code", is(404)))
                .andExpect(jsonPath("$.meta.status", is("error")));
    }

    @Test
    @DisplayName("GET /profiles/{id} - Should return profile in data object when found")
    void testGetProfileByIdFound() throws Exception {
        Profile profile = Profile.builder()
                .user(sampleUser)
                .name("John Doe")
                .role("Backend Engineer")
                .build();
        Profile savedProfile = profileRepository.save(profile);

        mockMvc.perform(get("/profiles/" + savedProfile.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.meta.code", is(200)))
                .andExpect(jsonPath("$.data.id", is(savedProfile.getId().intValue())))
                .andExpect(jsonPath("$.data.name", is("John Doe")));
    }

    @Test
    @DisplayName("GET /profiles/{id} - Should return profile by User ID fallback in data object")
    void testGetProfileByUserIdFallback() throws Exception {
        Profile profile = Profile.builder()
                .user(sampleUser)
                .name("Jane Developer")
                .role("Software Architect")
                .build();
        profileRepository.save(profile);

        mockMvc.perform(get("/profiles/" + sampleUser.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.meta.code", is(200)))
                .andExpect(jsonPath("$.data.name", is("Jane Developer")));
    }

    @Test
    @DisplayName("GET /profiles/{id} - Should return 400 Bad Request meta when ID is not a number")
    void testGetProfileInvalidIdFormat() throws Exception {
        mockMvc.perform(get("/profiles/invalid-id"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.meta.code", is(400)))
                .andExpect(jsonPath("$.meta.status", is("error")));
    }

    @Test
    @WithMockUser
    @DisplayName("POST /profiles - Should save and return new profile in data object")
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
                .andExpect(jsonPath("$.meta.code", is(200)))
                .andExpect(jsonPath("$.data.id", notNullValue()))
                .andExpect(jsonPath("$.data.name", is("New Member")));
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
    @DisplayName("PUT /profiles/{id} - Should update existing profile in DB and return data")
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
                .andExpect(jsonPath("$.meta.code", is(200)))
                .andExpect(jsonPath("$.data.name", is("Updated Name")))
                .andExpect(jsonPath("$.data.role", is("Senior Developer")));
    }

    @Test
    @WithMockUser
    @DisplayName("DELETE /profiles/{id} - Should delete profile from DB")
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
