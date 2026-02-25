package com.example.sahil.SignDocs.service;

import com.example.sahil.SignDocs.dto.CreateSigningRequest;
import com.example.sahil.SignDocs.dto.PublicSigningView;
import com.example.sahil.SignDocs.dto.SigningRequestResponse;
import com.example.sahil.SignDocs.enums.Action;
import com.example.sahil.SignDocs.enums.DocumentStatus;
import com.example.sahil.SignDocs.enums.SigningRequestStatus;
import com.example.sahil.SignDocs.model.Document;
import com.example.sahil.SignDocs.model.SigningRequest;
import com.example.sahil.SignDocs.model.User;
import com.example.sahil.SignDocs.repository.DocumentRepository;
import com.example.sahil.SignDocs.repository.SigningRequestRepository;
import com.example.sahil.SignDocs.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class SigningRequestService {

    private final SigningRequestRepository signingRequestRepository;
    private final DocumentRepository documentRepository;
    private final UserRepository userRepository;
    private final DocumentService documentService;
    private final AuditLogService auditLogService;

    // ==============================
    // CREATE SIGNING REQUEST
    // ==============================

    public SigningRequestResponse createSigningRequest(
            Long documentId,
            CreateSigningRequest request) {

        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new RuntimeException("Document not found"));

        validateOwner(document);

        if (document.getStatus() == DocumentStatus.COMPLETED) {
            throw new IllegalStateException("Cannot add signing request to completed document.");
        }

        SigningRequest signingRequest = new SigningRequest();
        signingRequest.setDocument(document);
        signingRequest.setRecipientEmail(request.getRecipientEmail());
        signingRequest.setToken(UUID.randomUUID().toString());
        signingRequest.setStatus(SigningRequestStatus.PENDING);
        signingRequest.setExpiresAt(LocalDateTime.now().plusDays(2));

        SigningRequest saved = signingRequestRepository.save(signingRequest);

        documentService.updateDocumentStatus(document);

        auditLogService.log(
                document,
                Action.SENT,
                getCurrentUser().getEmail(),
                "SYSTEM"
        );

        return mapToResponse(saved);
    }

    // ==============================
    // VALIDATE TOKEN (PUBLIC ACCESS)
    // ==============================

    @Transactional(readOnly = true)
    public SigningRequest validateToken(String token) {

        SigningRequest signingRequest = signingRequestRepository.findByToken(token)
                .orElseThrow(() -> new RuntimeException("Invalid signing token"));

        if (signingRequest.getStatus() == SigningRequestStatus.EXPIRED) {
            throw new IllegalStateException("Signing link expired.");
        }

        if (signingRequest.getStatus() == SigningRequestStatus.SIGNED) {
            throw new IllegalStateException("Document already signed.");
        }

        if (signingRequest.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new IllegalStateException("Signing link expired.");
        }

        return signingRequest;
    }

    // ==============================
    // RESEND SIGNING REQUEST
    // ==============================

    public SigningRequestResponse resendRequest(Long requestId) {

        SigningRequest signingRequest = signingRequestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Signing request not found"));

        validateOwner(signingRequest.getDocument());

        signingRequest.setToken(UUID.randomUUID().toString());
        signingRequest.setStatus(SigningRequestStatus.PENDING);
        signingRequest.setSignedAt(null);
        signingRequest.setExpiresAt(LocalDateTime.now().plusDays(2));

        signingRequestRepository.save(signingRequest);

        auditLogService.log(
                signingRequest.getDocument(),
                Action.SENT,
                getCurrentUser().getEmail(),
                "SYSTEM"
        );

        return mapToResponse(signingRequest);
    }

    // ==============================
    // EXPIRE OLD REQUESTS (SCHEDULER)
    // ==============================

    public void expireOldRequests() {

        List<SigningRequest> expiredRequests =
                signingRequestRepository.findByStatusAndExpiresAtBefore(
                        SigningRequestStatus.PENDING,
                        LocalDateTime.now()
                );

        for (SigningRequest request : expiredRequests) {

            request.setStatus(SigningRequestStatus.EXPIRED);
            signingRequestRepository.save(request);

            auditLogService.log(
                    request.getDocument(),
                    Action.EXPIRED,
                    request.getRecipientEmail(),
                    "SYSTEM"
            );

            documentService.updateDocumentStatus(request.getDocument());
        }
    }

    @Transactional(readOnly = true)
    public PublicSigningView getPublicSigningView(String token) {

        SigningRequest signingRequest = signingRequestRepository.findByToken(token)
                .orElseThrow(() -> new RuntimeException("Invalid signing token"));

        if (signingRequest.getStatus() == SigningRequestStatus.SIGNED) {
            throw new IllegalStateException("Document already signed.");
        }

        if (signingRequest.getStatus() == SigningRequestStatus.EXPIRED ||
                signingRequest.getExpiresAt().isBefore(LocalDateTime.now())) {

            throw new IllegalStateException("Signing link expired.");
        }

        PublicSigningView response = new PublicSigningView();
        response.setDocumentTitle(signingRequest.getDocument().getTitle());
        response.setStatus(signingRequest.getStatus());
        response.setExpiresAt(signingRequest.getExpiresAt());

        return response;
    }

    // ==============================
    // HELPERS
    // ==============================

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    private void validateOwner(Document document) {
        if (!document.getOwner().getId()
                .equals(getCurrentUser().getId())) {
            throw new AccessDeniedException("Not authorized");
        }
    }

    private SigningRequestResponse mapToResponse(SigningRequest request) {
        SigningRequestResponse response = new SigningRequestResponse();
        response.setId(request.getId());
        response.setRecipientEmail(request.getRecipientEmail());
        response.setStatus(request.getStatus());
        response.setExpiresAt(request.getExpiresAt());
        response.setSignedAt(request.getSignedAt());
        response.setToken(request.getToken());
        return response;
    }

    @Transactional(readOnly = true)
    public List<SigningRequestResponse> getByDocument(Long documentId) {

            Document document = documentRepository.findById(documentId)
                    .orElseThrow(() -> new RuntimeException("Document not found"));

            validateOwner(document); // Only owner can see requests

            return signingRequestRepository.findByDocument(document)
                    .stream()
                    .map(this::mapToResponse)
                    .toList();
    }

}