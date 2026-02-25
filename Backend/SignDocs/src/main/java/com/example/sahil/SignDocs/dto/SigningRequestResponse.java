package com.example.sahil.SignDocs.dto;

import com.example.sahil.SignDocs.enums.SigningRequestStatus;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class SigningRequestResponse {
    private Long id;
    private String recipientEmail;
    private SigningRequestStatus status;
    private String token;
    private LocalDateTime expiresAt;
    private LocalDateTime signedAt;
}
