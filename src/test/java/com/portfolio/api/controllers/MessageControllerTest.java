package com.portfolio.api.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.portfolio.api.models.Message;
import com.portfolio.api.repositories.MessageRepository;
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
class MessageControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        messageRepository.deleteAll();
    }

    @Test
    @DisplayName("POST /messages - Should return 400 Bad Request when payload is empty or invalid")
    void testCreateMessageValidationFailure() throws Exception {
        Message invalidMessage = new Message();

        mockMvc.perform(post("/messages")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidMessage)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.meta.code", is(400)))
                .andExpect(jsonPath("$.meta.status", is("error")))
                .andExpect(jsonPath("$.meta.message", notNullValue()));
    }

    @Test
    @DisplayName("POST /messages - Should save valid contact message and return 200")
    void testCreateMessageSuccess() throws Exception {
        Message validMessage = Message.builder()
                .name("Alex Recruiter")
                .email("alex@recruiter.com")
                .content("We would love to discuss an engineering role with you.")
                .build();

        mockMvc.perform(post("/messages")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validMessage)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.meta.code", is(200)))
                .andExpect(jsonPath("$.meta.status", is("success")))
                .andExpect(jsonPath("$.data.id", notNullValue()))
                .andExpect(jsonPath("$.data.name", is("Alex Recruiter")))
                .andExpect(jsonPath("$.data.email", is("alex@recruiter.com")));

        assertTrue(messageRepository.findAll().size() == 1);
    }

    @Test
    @WithMockUser
    @DisplayName("GET /messages - Should return all messages for authenticated admin")
    void testGetAllMessages() throws Exception {
        Message message = Message.builder()
                .name("Jane Contact")
                .email("jane@example.com")
                .content("Great portfolio!")
                .build();
        messageRepository.save(message);

        mockMvc.perform(get("/messages"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.meta.code", is(200)))
                .andExpect(jsonPath("$.meta.count", is(1)))
                .andExpect(jsonPath("$.data", hasSize(1)));
    }

    @Test
    @WithMockUser
    @DisplayName("DELETE /messages/{id} - Should delete message from DB")
    void testDeleteMessageSuccess() throws Exception {
        Message message = Message.builder()
                .name("Temporary")
                .email("temp@example.com")
                .content("To be deleted")
                .build();
        Message saved = messageRepository.save(message);

        mockMvc.perform(delete("/messages/" + saved.getId()))
                .andExpect(status().isNoContent());

        assertTrue(messageRepository.findById(saved.getId()).isEmpty());
    }
}
