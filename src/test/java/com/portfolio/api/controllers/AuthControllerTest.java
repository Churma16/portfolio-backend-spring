package com.portfolio.api.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.portfolio.api.dtos.AuthRequest;
import com.portfolio.api.models.User;
import com.portfolio.api.repositories.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
    }

    @Test
    @DisplayName("POST /login - Should return JWT token in data object when credentials match")
    void testLoginSuccess() throws Exception {
        User user = User.builder()
                .email("admin@portfolio.com")
                .password(passwordEncoder.encode("secret123"))
                .build();
        userRepository.save(user);

        AuthRequest authRequest = new AuthRequest();
        authRequest.setEmail("admin@portfolio.com");
        authRequest.setPassword("secret123");

        mockMvc.perform(post("/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(authRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.meta.code", is(200)))
                .andExpect(jsonPath("$.meta.status", is("success")))
                .andExpect(jsonPath("$.data.token", notNullValue()))
                .andExpect(jsonPath("$.data.email", is("admin@portfolio.com")));
    }

    @Test
    @DisplayName("POST /login - Should return 401 Unauthorized error meta when password is wrong")
    void testLoginWrongPassword() throws Exception {
        User user = User.builder()
                .email("admin@portfolio.com")
                .password(passwordEncoder.encode("secret123"))
                .build();
        userRepository.save(user);

        AuthRequest authRequest = new AuthRequest();
        authRequest.setEmail("admin@portfolio.com");
        authRequest.setPassword("wrongpassword");

        mockMvc.perform(post("/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(authRequest)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.meta.code", is(401)))
                .andExpect(jsonPath("$.meta.status", is("error")))
                .andExpect(jsonPath("$.meta.message", is("Invalid email or password")));
    }

    @Test
    @DisplayName("POST /login - Should return 401 Unauthorized error meta when user does not exist in DB")
    void testLoginUserNotFound() throws Exception {
        AuthRequest authRequest = new AuthRequest();
        authRequest.setEmail("nonexistent@portfolio.com");
        authRequest.setPassword("secret123");

        mockMvc.perform(post("/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(authRequest)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.meta.code", is(401)))
                .andExpect(jsonPath("$.meta.status", is("error")))
                .andExpect(jsonPath("$.meta.message", is("Invalid email or password")));
    }

    @Test
    @DisplayName("POST /login - Should return 401 Unauthorized when password is null without throwing 500")
    void testLoginNullPassword() throws Exception {
        AuthRequest authRequest = new AuthRequest();
        authRequest.setEmail("admin@portfolio.com");
        authRequest.setPassword(null);

        mockMvc.perform(post("/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(authRequest)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.meta.code", is(401)))
                .andExpect(jsonPath("$.meta.status", is("error")));
    }
}
