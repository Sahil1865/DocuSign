package com.example.sahil.SignDocs.controller;

import com.example.sahil.SignDocs.dto.CreateSigningRequest;
import com.example.sahil.SignDocs.dto.SigningRequestResponse;
import com.example.sahil.SignDocs.service.SigningRequestService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/signing-requests")
@RequiredArgsConstructor
public class SigningRequestController {

    private final SigningRequestService signingRequestService;

    // ==============================
    // CREATE SIGNING REQUEST
    // ==============================

    @PostMapping("/{documentId}")
    public ResponseEntity<SigningRequestResponse> createSigningRequest(
            @PathVariable Long documentId,
            @RequestBody CreateSigningRequest request) {

        SigningRequestResponse response =
                signingRequestService.createSigningRequest(documentId, request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // ==============================
    // RESEND SIGNING REQUEST
    // ==============================

    @PostMapping("/resend/{requestId}")
    public ResponseEntity<SigningRequestResponse> resendRequest(
            @PathVariable Long requestId) {

        SigningRequestResponse response =
                signingRequestService.resendRequest(requestId);

        return ResponseEntity.ok(response);
    }

    // ==============================
// GET SIGNING REQUESTS BY DOCUMENT
// ==============================

    @GetMapping("/document/{documentId}")
    public ResponseEntity<List<SigningRequestResponse>> getByDocument(
            @PathVariable Long documentId) {

        List<SigningRequestResponse> responses =
                signingRequestService.getByDocument(documentId);

        return ResponseEntity.ok(responses);
    }
}