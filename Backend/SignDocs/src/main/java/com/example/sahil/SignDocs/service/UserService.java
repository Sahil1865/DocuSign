package com.example.sahil.SignDocs.service;

import com.example.sahil.SignDocs.dto.AuthResponse;
import com.example.sahil.SignDocs.dto.LoginRequest;
import com.example.sahil.SignDocs.dto.RegisterRequest;
import com.example.sahil.SignDocs.dto.UserResponse;
import com.example.sahil.SignDocs.enums.Role;
import com.example.sahil.SignDocs.model.User;
import com.example.sahil.SignDocs.repository.UserRepository;
import com.example.sahil.SignDocs.security.JwtUtil;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder encoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authManager;

    public UserService(UserRepository userRepository, PasswordEncoder encoder, JwtUtil jwtUtil, AuthenticationManager authManager) {
        this.userRepository = userRepository;
        this.encoder = encoder;
        this.jwtUtil = jwtUtil;
        this.authManager = authManager;
    }

    @Transactional
    public UserResponse signup(RegisterRequest request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Email already in use");
        }
        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(encoder.encode(request.getPassword()));
        user.setRole(Role.USER);
        user.setVerified(false);

        User saved = userRepository.save(user);

        return mapToResponse(saved);
    }

    public AuthResponse login(LoginRequest request) {

        authManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        User dbUser = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new UsernameNotFoundException("User does not exist"));

        String token = jwtUtil.generateToken(
                dbUser.getEmail(),
                dbUser.getRole().name()
        );

        AuthResponse response = new AuthResponse();
        response.setAccessToken(token);
        response.setUserId(dbUser.getId());
        response.setName(dbUser.getName());
        response.setEmail(dbUser.getEmail());
        response.setRole(dbUser.getRole());

        return response;
    }

    public List<UserResponse> getAllUsers(){
        List<User> users= userRepository.findAll();

        return users.stream()
                .map(this::mapToResponse)
                .toList();
    }

    private UserResponse mapToResponse(User user) {
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setName(user.getName());
        response.setEmail(user.getEmail());
        response.setRole(user.getRole());
        return response;
    }
}