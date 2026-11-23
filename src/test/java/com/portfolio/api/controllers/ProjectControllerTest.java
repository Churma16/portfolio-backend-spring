package com.portfolio.api.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.portfolio.api.models.Project;
import com.portfolio.api.repositories.ProjectRepository;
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
class ProjectControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        projectRepository.deleteAll();
    }

    @Test
    @DisplayName("GET /projects - Should return all projects ordered by column_order asc")
    void testGetAllProjects() throws Exception {
        Project firstProject = Project.builder()
                .title("First Project")
                .slug("first-project")
                .columnOrder(1)
                .build();
        Project secondProject = Project.builder()
                .title("Second Project")
                .slug("second-project")
                .columnOrder(2)
                .build();
        projectRepository.save(firstProject);
        projectRepository.save(secondProject);

        mockMvc.perform(get("/projects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.meta.code", is(200)))
                .andExpect(jsonPath("$.meta.count", is(2)))
                .andExpect(jsonPath("$.data", hasSize(2)))
                .andExpect(jsonPath("$.data[0].slug", is("first-project")))
                .andExpect(jsonPath("$.data[1].slug", is("second-project")));
    }

    @Test
    @WithMockUser
    @DisplayName("POST /projects/{id}/reorder - Should swap order down with adjacent project")
    void testReorderProjectDown() throws Exception {
        Project projectOne = projectRepository.save(Project.builder()
                .title("Alpha Project")
                .slug("alpha-project")
                .columnOrder(10)
                .build());
        Project projectTwo = projectRepository.save(Project.builder()
                .title("Beta Project")
                .slug("beta-project")
                .columnOrder(20)
                .build());

        Map<String, String> payload = Map.of("direction", "down");

        mockMvc.perform(post("/projects/" + projectOne.getId() + "/reorder")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.meta.code", is(200)))
                .andExpect(jsonPath("$.meta.message", is("Project reordered successfully")));

        Project updatedProjectOne = projectRepository.findById(projectOne.getId()).orElseThrow();
        Project updatedProjectTwo = projectRepository.findById(projectTwo.getId()).orElseThrow();

        assertEquals(20, updatedProjectOne.getColumnOrder());
        assertEquals(10, updatedProjectTwo.getColumnOrder());
    }

    @Test
    @WithMockUser
    @DisplayName("POST /projects/{id}/reorder - Should swap order up with adjacent project")
    void testReorderProjectUp() throws Exception {
        Project projectOne = projectRepository.save(Project.builder()
                .title("Alpha Project")
                .slug("alpha-project")
                .columnOrder(10)
                .build());
        Project projectTwo = projectRepository.save(Project.builder()
                .title("Beta Project")
                .slug("beta-project")
                .columnOrder(20)
                .build());

        Map<String, String> payload = Map.of("direction", "up");

        mockMvc.perform(post("/projects/" + projectTwo.getId() + "/reorder")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.meta.code", is(200)))
                .andExpect(jsonPath("$.meta.message", is("Project reordered successfully")));

        Project updatedProjectOne = projectRepository.findById(projectOne.getId()).orElseThrow();
        Project updatedProjectTwo = projectRepository.findById(projectTwo.getId()).orElseThrow();

        assertEquals(20, updatedProjectOne.getColumnOrder());
        assertEquals(10, updatedProjectTwo.getColumnOrder());
    }

    @Test
    @WithMockUser
    @DisplayName("POST /projects/{id}/reorder - Should return 400 when direction is missing")
    void testReorderProjectMissingDirection() throws Exception {
        Project project = projectRepository.save(Project.builder()
                .title("Sample Project")
                .slug("sample-project")
                .columnOrder(1)
                .build());

        mockMvc.perform(post("/projects/" + project.getId() + "/reorder")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.meta.code", is(400)))
                .andExpect(jsonPath("$.meta.message", is("Direction is required")));
    }

    @Test
    @WithMockUser
    @DisplayName("POST /projects/{id}/reorder - Should return 400 when direction is invalid")
    void testReorderProjectInvalidDirection() throws Exception {
        Project project = projectRepository.save(Project.builder()
                .title("Sample Project")
                .slug("sample-project")
                .columnOrder(1)
                .build());

        mockMvc.perform(post("/projects/" + project.getId() + "/reorder")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("direction", "sideways"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.meta.code", is(400)))
                .andExpect(jsonPath("$.meta.message", is("Invalid direction. Must be 'up' or 'down'")));
    }

    @Test
    @WithMockUser
    @DisplayName("POST /projects/{id}/reorder - Should return 404 when project does not exist")
    void testReorderProjectNotFound() throws Exception {
        mockMvc.perform(post("/projects/99999/reorder")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("direction", "up"))))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.meta.code", is(404)))
                .andExpect(jsonPath("$.meta.message", is("Project not found")));
    }

    @Test
    @DisplayName("POST /projects/{id}/reorder - Should return 403 Forbidden when unauthenticated")
    void testReorderProjectUnauthenticated() throws Exception {
        mockMvc.perform(post("/projects/1/reorder")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("direction", "up"))))
                .andExpect(status().isForbidden());
    }
}
