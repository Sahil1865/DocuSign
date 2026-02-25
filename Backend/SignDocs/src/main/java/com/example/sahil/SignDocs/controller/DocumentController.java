package com.example.sahil.SignDocs.controller;

import com.example.sahil.SignDocs.dto.AuditLogResponse;
import com.example.sahil.SignDocs.dto.DocumentDetailsResponse;
import com.example.sahil.SignDocs.dto.DocumentResponse;
import com.example.sahil.SignDocs.service.DocumentService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/documents")
@RequiredArgsConstructor
public class DocumentController {

    private final DocumentService documentService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<DocumentResponse> createDocument(
            @RequestParam("file") MultipartFile file,
            @RequestParam("title") String title) {

        DocumentResponse response =
                documentService.createDocument(file, title);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // ==============================
    // GET ALL USER DOCUMENTS
    // ==============================

    @GetMapping
    public ResponseEntity<List<DocumentResponse>> getUserDocuments() {
        return ResponseEntity.ok(
                documentService.getDocumentsForCurrentUser()
        );
    }

    // ==============================
    // GET DOCUMENT DETAILS
    // ==============================

    @GetMapping("/{id}")
    public ResponseEntity<DocumentDetailsResponse> getDocument(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                documentService.getDocumentById(id)
        );
    }

    // ==============================
    // DELETE DOCUMENT
    // ==============================

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDocument(@PathVariable Long id) {

        documentService.deleteDocument(id);
        return ResponseEntity.noContent().build();
    }


    // ==============================
    // AUDIT HISTORY
    // ==============================

    @GetMapping("/{id}/audit")
    public ResponseEntity<List<AuditLogResponse>> getAuditLogs(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                documentService.getAuditLogs(id)
        );
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> downloadDocument(@PathVariable Long id) {

        Resource resource = documentService.downloadDocument(id);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"signed-document.pdf\"")
                .body(resource);
    }


}