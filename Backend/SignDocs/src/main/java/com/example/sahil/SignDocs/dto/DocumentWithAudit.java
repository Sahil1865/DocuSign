package com.example.sahil.SignDocs.dto;

import lombok.Data;

import java.util.List;

@Data
public class DocumentWithAudit {
    private DocumentResponse document;
    private List<SigningRequestResponse> signingRequests;
    private List<AuditLogResponse> auditLogs;

}
