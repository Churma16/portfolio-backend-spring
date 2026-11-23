package com.portfolio.api.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.portfolio.api.models.WorkExperience;
import com.portfolio.api.repositories.WorkExperienceRepository;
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

import java.util.Map;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class WorkExperienceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private WorkExperienceRepository workExperienceRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        workExperienceRepository.deleteAll();
    }

    @Test
    @DisplayName("GET /work-experiences - Should return all work experiences ordered by column_order asc")
    void testGetAllWorkExperiences() throws Exception {
        workExperienceRepository.save(WorkExperience.builder()
                .company("Company A")
                .position("Junior Dev")
                .columnOrder(1)
                .build());
        workExperienceRepository.save(WorkExperience.builder()
                .company("Company B")
                .position("Senior Dev")
                .columnOrder(2)
                .build());

        mockMvc.perform(get("/work-experiences"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.meta.code", is(200)))
                .andExpect(jsonPath("$.meta.count", is(2)))
                .andExpect(jsonPath("$.data", hasSize(2)))
                .andExpect(jsonPath("$.data[0].company", is("Company A")))
                .andExpect(jsonPath("$.data[1].company", is("Company B")));
    }

    @Test
    @WithMockUser
    @DisplayName("POST /work-experiences/{id}/reorder - Should swap order down with adjacent work experience")
    void testReorderWorkExperienceDown() throws Exception {
        WorkExperience expOne = workExperienceRepository.save(WorkExperience.builder()
                .company("Tech Corp")
                .position("Backend Engineer")
                .columnOrder(10)
                .build());
        WorkExperience expTwo = workExperienceRepository.save(WorkExperience.builder()
                .company("Global Systems")
                .position("Tech Lead")
                .columnOrder(20)
                .build());

        Map<String, String> payload = Map.of("direction", "down");

        mockMvc.perform(post("/work-experiences/" + expOne.getId() + "/reorder")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.meta.code", is(200)))
                .andExpect(jsonPath("$.meta.message", is("Work experience reordered successfully")));

        WorkExperience updatedExpOne = workExperienceRepository.findById(expOne.getId()).orElseThrow();
        WorkExperience updatedExpTwo = workExperienceRepository.findById(expTwo.getId()).orElseThrow();

        assertEquals(20, updatedExpOne.getColumnOrder());
        assertEquals(10, updatedExpTwo.getColumnOrder());
    }

    @Test
    @WithMockUser
    @DisplayName("POST /work-experiences/{id}/reorder - Should swap order up with adjacent work experience")
    void testReorderWorkExperienceUp() throws Exception {
        WorkExperience expOne = workExperienceRepository.save(WorkExperience.builder()
                .company("Tech Corp")
                .position("Backend Engineer")
                .columnOrder(10)
                .build());
        WorkExperience expTwo = workExperienceRepository.save(WorkExperience.builder()
                .company("Global Systems")
                .position("Tech Lead")
                .columnOrder(20)
                .build());

        Map<String, String> payload = Map.of("direction", "up");

        mockMvc.perform(post("/work-experiences/" + expTwo.getId() + "/reorder")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.meta.code", is(200)))
                .andExpect(jsonPath("$.meta.message", is("Work experience reordered successfully")));

        WorkExperience updatedExpOne = workExperienceRepository.findById(expOne.getId()).orElseThrow();
        WorkExperience updatedExpTwo = workExperienceRepository.findById(expTwo.getId()).orElseThrow();

        assertEquals(20, updatedExpOne.getColumnOrder());
        assertEquals(10, updatedExpTwo.getColumnOrder());
    }

    @Test
    @WithMockUser
    @DisplayName("POST /work-experiences/{id}/reorder - Should return 400 when direction is missing")
    void testReorderWorkExperienceMissingDirection() throws Exception {
        WorkExperience exp = workExperienceRepository.save(WorkExperience.builder()
                .company("StartUp")
                .position("Founder")
                .columnOrder(1)
                .build());

        mockMvc.perform(post("/work-experiences/" + exp.getId() + "/reorder")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.meta.code", is(400)))
                .andExpect(jsonPath("$.meta.message", is("Direction is required")));
    }

    @Test
    @DisplayName("POST /work-experiences/{id}/reorder - Should return 403 Forbidden when unauthenticated")
    void testReorderWorkExperienceUnauthenticated() throws Exception {
        mockMvc.perform(post("/work-experiences/1/reorder")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("direction", "up"))))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("GET /work-experiences - Should format startDate and endDate as 'MMM yyyy'")
    void testDateFormatting() throws Exception {
        workExperienceRepository.save(WorkExperience.builder()
                .company("Format Test Corp")
                .position("Lead Architect")
                .startDate("2023-08-01")
                .endDate("2024-05-15")
                .columnOrder(1)
                .build());

        mockMvc.perform(get("/work-experiences"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].start_date", is("Aug 2023")))
                .andExpect(jsonPath("$.data[0].end_date", is("May 2024")));
    }

    @Test
    @DisplayName("GET /work-experiences - Should handle null endDate for current positions")
    void testNullEndDateFormatting() throws Exception {
        workExperienceRepository.save(WorkExperience.builder()
                .company("Current Job Inc")
                .position("Principal Engineer")
                .startDate("2022-01-10")
                .endDate(null)
                .isCurrent(true)
                .columnOrder(1)
                .build());

        mockMvc.perform(get("/work-experiences"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].start_date", is("Jan 2022")))
                .andExpect(jsonPath("$.data[0].end_date", nullValue()));
    }
}
