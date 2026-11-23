package com.portfolio.api.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.portfolio.api.models.TechStack;
import com.portfolio.api.repositories.TechStackRepository;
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
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class TechStackControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TechStackRepository techStackRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        techStackRepository.deleteAll();
    }

    @Test
    @DisplayName("GET /tech-stacks - Should return all tech stacks ordered by column_order asc")
    void testGetAllTechStacks() throws Exception {
        techStackRepository.save(TechStack.builder().name("Java").slug("java").columnOrder(1).build());
        techStackRepository.save(TechStack.builder().name("Go").slug("go").columnOrder(2).build());

        mockMvc.perform(get("/tech-stacks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.meta.code", is(200)))
                .andExpect(jsonPath("$.meta.count", is(2)))
                .andExpect(jsonPath("$.data", hasSize(2)))
                .andExpect(jsonPath("$.data[0].slug", is("java")))
                .andExpect(jsonPath("$.data[1].slug", is("go")));
    }

    @Test
    @WithMockUser
    @DisplayName("POST /tech-stacks/{id}/reorder - Should swap order down with adjacent tech stack")
    void testReorderTechStackDown() throws Exception {
        TechStack first = techStackRepository.save(TechStack.builder().name("React").slug("react").columnOrder(5).build());
        TechStack second = techStackRepository.save(TechStack.builder().name("Vue").slug("vue").columnOrder(15).build());

        Map<String, String> payload = Map.of("direction", "down");

        mockMvc.perform(post("/tech-stacks/" + first.getId() + "/reorder")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.meta.code", is(200)))
                .andExpect(jsonPath("$.meta.message", is("Tech stack reordered successfully")));

        TechStack updatedFirst = techStackRepository.findById(first.getId()).orElseThrow();
        TechStack updatedSecond = techStackRepository.findById(second.getId()).orElseThrow();

        assertEquals(15, updatedFirst.getColumnOrder());
        assertEquals(5, updatedSecond.getColumnOrder());
    }

    @Test
    @WithMockUser
    @DisplayName("POST /tech-stacks/{id}/reorder - Should swap order up with adjacent tech stack")
    void testReorderTechStackUp() throws Exception {
        TechStack first = techStackRepository.save(TechStack.builder().name("React").slug("react").columnOrder(5).build());
        TechStack second = techStackRepository.save(TechStack.builder().name("Vue").slug("vue").columnOrder(15).build());

        Map<String, String> payload = Map.of("direction", "up");

        mockMvc.perform(post("/tech-stacks/" + second.getId() + "/reorder")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.meta.code", is(200)))
                .andExpect(jsonPath("$.meta.message", is("Tech stack reordered successfully")));

        TechStack updatedFirst = techStackRepository.findById(first.getId()).orElseThrow();
        TechStack updatedSecond = techStackRepository.findById(second.getId()).orElseThrow();

        assertEquals(15, updatedFirst.getColumnOrder());
        assertEquals(5, updatedSecond.getColumnOrder());
    }

    @Test
    @WithMockUser
    @DisplayName("POST /tech-stacks/{id}/reorder - Should return 400 when direction is missing")
    void testReorderTechStackMissingDirection() throws Exception {
        TechStack stack = techStackRepository.save(TechStack.builder().name("Docker").slug("docker").columnOrder(1).build());

        mockMvc.perform(post("/tech-stacks/" + stack.getId() + "/reorder")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.meta.code", is(400)))
                .andExpect(jsonPath("$.meta.message", is("Direction is required")));
    }

    @Test
    @DisplayName("POST /tech-stacks/{id}/reorder - Should return 403 Forbidden when unauthenticated")
    void testReorderTechStackUnauthenticated() throws Exception {
        mockMvc.perform(post("/tech-stacks/1/reorder")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("direction", "up"))))
                .andExpect(status().isForbidden());
    }
}
