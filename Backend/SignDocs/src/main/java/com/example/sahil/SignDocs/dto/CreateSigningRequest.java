package com.example.sahil.SignDocs.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CreateSigningRequest {
    @Email
    @NotBlank
    private String recipientEmail;

    @Future
    private LocalDateTime expiresAt;
}
