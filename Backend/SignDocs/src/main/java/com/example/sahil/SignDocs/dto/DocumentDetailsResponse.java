package com.example.sahil.SignDocs.dto;

import com.example.sahil.SignDocs.enums.DocumentStatus;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class DocumentDetailsResponse {
    private Long id;
    private String title;
    private String fileName;
    private DocumentStatus status;
    private String ownerName;
    private LocalDateTime createdAt;

    private List<SigningRequestResponse> signingRequests;
}
