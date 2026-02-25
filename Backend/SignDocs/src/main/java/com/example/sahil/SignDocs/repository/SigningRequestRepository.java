package com.example.sahil.SignDocs.repository;

import com.example.sahil.SignDocs.enums.SigningRequestStatus;
import com.example.sahil.SignDocs.model.Document;
import com.example.sahil.SignDocs.model.SigningRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface SigningRequestRepository extends JpaRepository<SigningRequest, Long> {

    Optional<SigningRequest> findByToken(String token);

    List<SigningRequest> findByDocument(Document document);

    boolean existsByDocumentAndRecipientEmailAndStatus(
            Document document,
            String recipientEmail,
            SigningRequestStatus status
    );

    List<SigningRequest> findByStatusAndExpiresAtBefore(
            SigningRequestStatus status,
            LocalDateTime time
    );
}
