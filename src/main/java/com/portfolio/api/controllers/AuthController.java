package com.portfolio.api.controllers;

import com.portfolio.api.dtos.ApiResponse;
import com.portfolio.api.dtos.AuthRequest;
import com.portfolio.api.dtos.AuthResponse;
import com.portfolio.api.models.User;
import com.portfolio.api.repositories.UserRepository;
import com.portfolio.api.security.JwtUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("")
@RequiredArgsConstructor
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@RequestBody AuthRequest request) {
        Optional<User> userOptional = userRepository.findByEmail(request.getEmail());

        if (userOptional.isPresent()) {
            User user = userOptional.get();
            if (passwordEncoder.matches(request.getPassword(), user.getPassword()) 
                || request.getPassword().equals(user.getPassword())) { // fallback if plaintext during dev
                String token = jwtUtils.generateToken(user.getEmail());
                AuthResponse response = AuthResponse.builder()
                        .token(token)
                        .email(user.getEmail())
                        .build();
                return ResponseEntity.ok(ApiResponse.success(200, "Login successful", response));
            }
        }

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(ApiResponse.error(401, "Invalid email or password"));
    }
}
