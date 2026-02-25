package com.example.sahil.SignDocs.controller;


import com.example.sahil.SignDocs.dto.AuthResponse;
import com.example.sahil.SignDocs.dto.LoginRequest;
import com.example.sahil.SignDocs.dto.RegisterRequest;
import com.example.sahil.SignDocs.dto.UserResponse;
import com.example.sahil.SignDocs.repository.UserRepository;
import com.example.sahil.SignDocs.security.JwtUtil;
import com.example.sahil.SignDocs.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
public class UserController {
    private final UserRepository userRepository;
    private final PasswordEncoder encoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authManager;
    private final UserService userService;

    public UserController(UserRepository userRepository, PasswordEncoder encoder, JwtUtil jwtUtil, AuthenticationManager authManager, UserService userService) {
        this.userRepository = userRepository;
        this.encoder = encoder;
        this.jwtUtil = jwtUtil;
        this.authManager = authManager;
        this.userService = userService;
    }

    @PostMapping("/api/auth/register")
    public ResponseEntity<UserResponse> signup(
            @Valid @RequestBody RegisterRequest request) {

        UserResponse response = userService.signup(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/api/auth/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request) {

        AuthResponse response = userService.login(request);
        return ResponseEntity.ok(response);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/api/users")
    public List<UserResponse> getAllUsers() {
        return userService.getAllUsers();
    }

}
