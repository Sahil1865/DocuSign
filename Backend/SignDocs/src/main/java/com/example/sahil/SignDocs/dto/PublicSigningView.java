package com.example.sahil.SignDocs.dto;

import com.example.sahil.SignDocs.enums.SigningRequestStatus;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class PublicSigningView {
    private String DocumentTitle;
    private SigningRequestStatus status;
    private LocalDateTime expiresAt;
    private boolean isExpired;
    private boolean alreadySigned;
}
