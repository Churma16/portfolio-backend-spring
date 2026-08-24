package com.portfolio.api.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.portfolio.api.models.Category;
import com.portfolio.api.repositories.CategoryRepository;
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
class CategoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        categoryRepository.deleteAll();
    }

    @Test
    @DisplayName("GET /categories - Should return all categories inside data array with meta count")
    void testGetAllCategories() throws Exception {
        Category category = Category.builder()
                .name("Web Development")
                .slug("web-development")
                .color("#FF0000")
                .build();
        categoryRepository.save(category);

        mockMvc.perform(get("/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.meta.code", is(200)))
                .andExpect(jsonPath("$.meta.status", is("success")))
                .andExpect(jsonPath("$.meta.count", is(1)))
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].name", is("Web Development")))
                .andExpect(jsonPath("$.data[0].slug", is("web-development")));
    }

    @Test
    @DisplayName("GET /categories/{id} - Should return category in data object when found")
    void testGetCategoryByIdFound() throws Exception {
        Category category = Category.builder()
                .name("Mobile Development")
                .slug("mobile-development")
                .build();
        Category savedCategory = categoryRepository.save(category);

        mockMvc.perform(get("/categories/" + savedCategory.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.meta.code", is(200)))
                .andExpect(jsonPath("$.meta.status", is("success")))
                .andExpect(jsonPath("$.data.id", is(savedCategory.getId().intValue())))
                .andExpect(jsonPath("$.data.name", is("Mobile Development")));
    }

    @Test
    @DisplayName("GET /categories/{id} - Should return 404 Not Found error meta when category not in DB")
    void testGetCategoryByIdNotFound() throws Exception {
        mockMvc.perform(get("/categories/9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.meta.code", is(404)))
                .andExpect(jsonPath("$.meta.status", is("error")))
                .andExpect(jsonPath("$.meta.message", is("Category not found")));
    }

    @Test
    @WithMockUser
    @DisplayName("POST /categories - Should save category and auto-generate slug in response data")
    void testCreateCategorySuccess() throws Exception {
        Category categoryRequest = Category.builder()
                .name("Cloud Architecture")
                .color("#0000FF")
                .build();

        mockMvc.perform(post("/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(categoryRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.meta.code", is(200)))
                .andExpect(jsonPath("$.meta.status", is("success")))
                .andExpect(jsonPath("$.data.id", notNullValue()))
                .andExpect(jsonPath("$.data.name", is("Cloud Architecture")))
                .andExpect(jsonPath("$.data.slug", is("cloud-architecture")));

        assertTrue(categoryRepository.findBySlug("cloud-architecture").isPresent());
    }

    @Test
    @WithMockUser
    @DisplayName("POST /categories - Should honor custom slug in response data if provided")
    void testCreateCategoryCustomSlug() throws Exception {
        Category categoryRequest = Category.builder()
                .name("Artificial Intelligence")
                .slug("custom-ai-slug")
                .color("#00FF88")
                .build();

        mockMvc.perform(post("/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(categoryRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.meta.code", is(200)))
                .andExpect(jsonPath("$.data.name", is("Artificial Intelligence")))
                .andExpect(jsonPath("$.data.slug", is("custom-ai-slug")));

        assertTrue(categoryRepository.findBySlug("custom-ai-slug").isPresent());
    }

    @Test
    @DisplayName("POST /categories - Should return 403 Forbidden when unauthenticated")
    void testCreateCategoryUnauthenticated() throws Exception {
        Category categoryRequest = Category.builder()
                .name("Unauthorized Category")
                .build();

        mockMvc.perform(post("/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(categoryRequest)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser
    @DisplayName("PUT /categories/{id} - Should update existing category and return updated data")
    void testUpdateCategorySuccess() throws Exception {
        Category existingCategory = Category.builder()
                .name("Old Category")
                .slug("old-category")
                .build();
        Category savedCategory = categoryRepository.save(existingCategory);

        Category updateRequest = Category.builder()
                .name("Updated Category")
                .build();

        mockMvc.perform(put("/categories/" + savedCategory.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.meta.code", is(200)))
                .andExpect(jsonPath("$.data.name", is("Updated Category")))
                .andExpect(jsonPath("$.data.slug", is("updated-category")));
    }

    @Test
    @WithMockUser
    @DisplayName("DELETE /categories/{id} - Should delete category from DB")
    void testDeleteCategorySuccess() throws Exception {
        Category category = Category.builder()
                .name("Temporary Category")
                .slug("temporary-category")
                .build();
        Category savedCategory = categoryRepository.save(category);

        mockMvc.perform(delete("/categories/" + savedCategory.getId()))
                .andExpect(status().isNoContent());

        assertTrue(categoryRepository.findById(savedCategory.getId()).isEmpty());
    }
}
