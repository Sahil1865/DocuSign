package com.example.sahil.SignDocs.dto;

import com.example.sahil.SignDocs.enums.Action;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AuditLogResponse {
    private Action action;
    private String performedBy;
    private String ipAddress;
    private LocalDateTime timestamp;
    private String details;
}
