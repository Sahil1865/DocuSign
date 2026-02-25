package com.example.sahil.SignDocs.dto;

import com.example.sahil.SignDocs.enums.Role;
import lombok.Data;
import org.springframework.cglib.core.Local;

import java.time.LocalDateTime;

@Data
public class AuthResponse {

    private String accessToken;
    private String tokenType = "Bearer";

    private Long userId;
    private String name;
    private String email;
    private Role role;
    private boolean isVerified;
}
