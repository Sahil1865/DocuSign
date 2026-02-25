package com.example.sahil.SignDocs.dto;

import com.example.sahil.SignDocs.enums.DocumentStatus;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class DocumentResponse {
    private Long id;
    private String fileName;
    private String title;
    private DocumentStatus status;
    private String ownerName;
    private LocalDateTime createdAt;
}
