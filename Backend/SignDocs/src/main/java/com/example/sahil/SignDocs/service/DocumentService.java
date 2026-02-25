package com.example.sahil.SignDocs.service;

import com.example.sahil.SignDocs.dto.AuditLogResponse;
import com.example.sahil.SignDocs.dto.DocumentDetailsResponse;
import com.example.sahil.SignDocs.dto.DocumentResponse;
import com.example.sahil.SignDocs.dto.SigningRequestResponse;
import com.example.sahil.SignDocs.enums.Action;
import com.example.sahil.SignDocs.enums.DocumentStatus;
import com.example.sahil.SignDocs.enums.SigningRequestStatus;
import com.example.sahil.SignDocs.model.AuditLog;
import com.example.sahil.SignDocs.model.Document;
import com.example.sahil.SignDocs.model.SigningRequest;
import com.example.sahil.SignDocs.model.User;
import com.example.sahil.SignDocs.repository.AuditLogRepository;
import com.example.sahil.SignDocs.repository.DocumentRepository;
import com.example.sahil.SignDocs.repository.SigningRequestRepository;
import com.example.sahil.SignDocs.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.core.io.Resource;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final SigningRequestRepository signingRequestRepository;
    private final FileService fileService;
    private final UserRepository userRepository;
    private final AuditLogService auditLogService;
    private final AuditLogRepository auditLogRepository;

    // ==============================
    // CREATE DOCUMENT
    // ==============================

    public DocumentResponse createDocument(MultipartFile file, String title) {

        User currentUser = getCurrentUser();

        String storedFileName = fileService.storeFile(file);
        String fileHash = fileService.calculateHash(storedFileName);

        Document document = new Document();
        document.setTitle(title);
        document.setFilePath(storedFileName);
        document.setFileHash(fileHash);
        document.setOwner(currentUser);
        document.setStatus(DocumentStatus.DRAFT);

        Document saved = documentRepository.save(document);

        auditLogService.log(
                saved,
                Action.CREATED,
                currentUser.getEmail(),
                "SYSTEM"
        );

        return mapToResponse(saved);
    }

    // ==============================
    // GET DOCUMENT BY ID
    // ==============================

    @Transactional(readOnly = true)
    public DocumentDetailsResponse getDocumentById(Long id) {

        Document document = documentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Document not found"));

        validateOwner(document);

        return mapToDetailsResponse(document);
    }

    // ==============================
    // GET USER DOCUMENTS
    // ==============================

    @Transactional(readOnly = true)
    public List<DocumentResponse> getDocumentsForCurrentUser() {

        User currentUser = getCurrentUser();

        return documentRepository.findByOwner(currentUser)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // ==============================
    // DELETE DOCUMENT
    // ==============================

    public void deleteDocument(Long id) {
        Document document = documentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Document not found"));

        if (document.getStatus() != DocumentStatus.DRAFT) {
            throw new IllegalStateException("Only DRAFT documents can be deleted");
        }

        documentRepository.delete(document);
    }

    // ==============================
    // UPDATE STATUS (CENTRALIZED)
    // ==============================

    public void updateDocumentStatus(Document document) {

        List<SigningRequest> requests =
                signingRequestRepository.findByDocument(document);

        if (requests.isEmpty()) {
            document.setStatus(DocumentStatus.DRAFT);
        }
        else if (requests.stream()
                .allMatch(r -> r.getStatus() == SigningRequestStatus.SIGNED)) {

            document.setStatus(DocumentStatus.COMPLETED);
        }
        else if (requests.stream()
                .allMatch(r -> r.getStatus() == SigningRequestStatus.EXPIRED)) {

            document.setStatus(DocumentStatus.EXPIRED);
        }
        else {
            document.setStatus(DocumentStatus.SENT);
        }

        documentRepository.save(document);
    }

    // ==============================
    // PRIVATE HELPERS
    // ==============================

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    public void validateOwner(Document document) {
        User currentUser = getCurrentUser();

        if (!document.getOwner().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("Not authorized");
        }
    }

    
    
    @Transactional(readOnly = true)
    public Resource downloadDocument(Long documentId) {

        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new RuntimeException("Document not found"));

        User currentUser = getCurrentUser();

        boolean isOwner = document.getOwner().getId()
                .equals(currentUser.getId());

        boolean isSignedUser =
                signingRequestRepository.existsByDocumentAndRecipientEmailAndStatus(
                        document,
                        currentUser.getEmail(),
                        SigningRequestStatus.SIGNED
                );

        if (!isOwner && !isSignedUser) {
            throw new AccessDeniedException("Not authorized to download this document.");
        }

        return fileService.loadFile(document.getFilePath());
    }

    private DocumentResponse mapToResponse(Document document) {
        DocumentResponse response = new DocumentResponse();
        response.setId(document.getId());
        response.setTitle(document.getTitle());
        response.setStatus(document.getStatus());
        response.setOwnerName(document.getOwner().getName());
        response.setCreatedAt(document.getCreatedAt());
        return response;
    }

    private DocumentDetailsResponse mapToDetailsResponse(Document document) {

        List<SigningRequestResponse> signingResponses =
                document.getSigningRequests()
                        .stream()
                        .map(req -> {
                            SigningRequestResponse r = new SigningRequestResponse();
                            r.setId(req.getId());
                            r.setRecipientEmail(req.getRecipientEmail());
                            r.setStatus(req.getStatus());
                            r.setExpiresAt(req.getExpiresAt());
                            r.setSignedAt(req.getSignedAt());
                            return r;
                        })
                        .toList();

        DocumentDetailsResponse response = new DocumentDetailsResponse();
        response.setId(document.getId());
        response.setTitle(document.getTitle());
        response.setStatus(document.getStatus());
        response.setSigningRequests(signingResponses);
        response.setCreatedAt(document.getCreatedAt());

        return response;
    }

    private AuditLogResponse mapToAuditResponse(AuditLog log) {

        AuditLogResponse response = new AuditLogResponse();
        response.setAction(Action.valueOf(log.getAction().name()));
        response.setPerformedBy(log.getPerformedBy());
        response.setIpAddress(log.getIpAddress());
        response.setTimestamp(log.getTimestamp());

        return response;
    }

    @Transactional(readOnly = true)
    public List<AuditLogResponse> getAuditLogs(Long documentId) {

        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new RuntimeException("Document not found"));

        validateOwner(document);

        return auditLogRepository
                .findByDocumentOrderByTimestampAsc(document)
                .stream()
                .map(this::mapToAuditResponse)
                .toList();
    }
}