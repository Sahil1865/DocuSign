package com.example.sahil.SignDocs.controller;

import com.example.sahil.SignDocs.dto.PublicSigningView;
import com.example.sahil.SignDocs.dto.SignatureRequest;
import com.example.sahil.SignDocs.enums.SigningRequestStatus;
import com.example.sahil.SignDocs.model.Document;
import com.example.sahil.SignDocs.model.SigningRequest;
import com.example.sahil.SignDocs.repository.SigningRequestRepository;
import com.example.sahil.SignDocs.service.SignatureService;
import com.example.sahil.SignDocs.service.SigningRequestService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;

@RestController
@RequestMapping("/api/public")
@RequiredArgsConstructor
public class PublicSigningController {

    private final SigningRequestService signingRequestService;
    private final SignatureService signatureService;
    private final SigningRequestRepository signingRequestRepository;

    @Value("${file.upload-dir}")
    private String uploadDir;

    // ===============================
    // GET SIGNING VIEW (TOKEN VALIDATION)
    // ===============================
    @GetMapping("/sign/{token}")
    public ResponseEntity<PublicSigningView> getSigningView(
            @PathVariable String token) {

        PublicSigningView response =
                signingRequestService.getPublicSigningView(token);

        return ResponseEntity.ok(response);
    }

    // ===============================
    // APPLY SIGNATURE
    // ===============================
    @PostMapping("/sign/{token}")
    public ResponseEntity<Void> signDocument(
            @PathVariable String token,
            @RequestBody SignatureRequest request) {

        signatureService.applySignature(token, request);

        return ResponseEntity.ok().build();
    }

    // ===============================
    // DOWNLOAD PDF FOR PREVIEW
    // ===============================
    @GetMapping("/download/{token}")
    public ResponseEntity<Resource> downloadForSigning(
            @PathVariable String token) throws IOException {

        SigningRequest signingRequest =
                signingRequestRepository.findByToken(token)
                        .orElseThrow(() -> new RuntimeException("Invalid signing token"));

        if (signingRequest.getStatus() == SigningRequestStatus.EXPIRED) {
            throw new IllegalStateException("Signing link expired.");
        }

        Document document = signingRequest.getDocument();

        Path filePath = Paths.get(uploadDir)
                .resolve(document.getFilePath());

        Resource resource = new UrlResource(filePath.toUri());

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .body(resource);
    }
}