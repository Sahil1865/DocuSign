package com.example.sahil.SignDocs.service;

import com.example.sahil.SignDocs.dto.AuditLogResponse;
import com.example.sahil.SignDocs.enums.Action;
import com.example.sahil.SignDocs.model.AuditLog;
import com.example.sahil.SignDocs.model.Document;
import com.example.sahil.SignDocs.model.User;
import com.example.sahil.SignDocs.repository.AuditLogRepository;
import com.example.sahil.SignDocs.repository.DocumentRepository;
import com.example.sahil.SignDocs.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;
    private final DocumentRepository documentRepository;
    private final UserRepository userRepository;

    public void log(Document document,
                    Action action,
                    String performedBy,
                    String ipAddress) {

        try {

            AuditLog auditLog = new AuditLog();
            auditLog.setDocument(document);
            auditLog.setAction(action);
            auditLog.setPerformedBy(performedBy);
            auditLog.setIpAddress(ipAddress);
            auditLog.setTimestamp(LocalDateTime.now());

            auditLogRepository.save(auditLog);

        } catch (Exception e) {
            // Do NOT break main business flow if audit fails
            System.err.println("Audit logging failed: " + e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public List<AuditLogResponse> getAuditLogs(Long documentId) {

        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new RuntimeException("Document not found"));

        validateOwner(document);

        return auditLogRepository.findByDocumentOrderByTimestampAsc(document)
                .stream()
                .map(this::mapToAuditResponse)
                .toList();
    }

    public void validateOwner(Document document) {
        User currentUser = getCurrentUser();

        if (!document.getOwner().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("Not authorized");
        }
    }

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    private AuditLogResponse mapToAuditResponse(AuditLog log) {
        AuditLogResponse response = new AuditLogResponse();
        response.setAction(Action.valueOf(log.getAction().name()));
        response.setPerformedBy(log.getPerformedBy());
        response.setIpAddress(log.getIpAddress());
        response.setTimestamp(log.getTimestamp());
        return response;
    }
}