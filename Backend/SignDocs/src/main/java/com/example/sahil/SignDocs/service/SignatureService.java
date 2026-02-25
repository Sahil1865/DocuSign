package com.example.sahil.SignDocs.service;

import com.example.sahil.SignDocs.dto.SignatureRequest;
import com.example.sahil.SignDocs.enums.Action;
import com.example.sahil.SignDocs.enums.DocumentStatus;
import com.example.sahil.SignDocs.enums.SigningRequestStatus;
import com.example.sahil.SignDocs.model.Document;
import com.example.sahil.SignDocs.model.Signature;
import com.example.sahil.SignDocs.model.SigningRequest;
import com.example.sahil.SignDocs.repository.DocumentRepository;
import com.example.sahil.SignDocs.repository.SignatureRepository;
import com.example.sahil.SignDocs.repository.SigningRequestRepository;
import lombok.RequiredArgsConstructor;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class SignatureService {

    private final SigningRequestRepository signingRequestRepository;
    private final SignatureRepository signatureRepository;
    private final DocumentRepository documentRepository;
    private final FileService fileService;
    private final DocumentService documentService;
    private final AuditLogService auditLogService;

    @Value("${file.upload-dir}")
    private String uploadDir;

    public void applySignature(String token, SignatureRequest request) {

        SigningRequest signingRequest = signingRequestRepository.findByToken(token)
                .orElseThrow(() -> new RuntimeException("Invalid signing token"));

        if (signingRequest.getStatus() != SigningRequestStatus.PENDING) {
            throw new IllegalStateException("Signing request is not active.");
        }

        Document document = signingRequest.getDocument();

        if (document.getStatus() == DocumentStatus.COMPLETED) {
            throw new IllegalStateException("Document already completed.");
        }

        try {

            Path originalPath = Paths.get(uploadDir)
                    .resolve(document.getFilePath());

            PDDocument pdfDocument = PDDocument.load(originalPath.toFile());

            byte[] imageBytes = Base64.getDecoder()
                    .decode(request.getBase64SignatureImage());

            PDImageXObject pdImage = PDImageXObject.createFromByteArray(
                    pdfDocument,
                    imageBytes,
                    "signature"
            );

            PDPage page = pdfDocument.getPage(request.getPageNumber());

            PDPageContentStream contentStream =
                    new PDPageContentStream(pdfDocument, page,
                            PDPageContentStream.AppendMode.APPEND, true);

            contentStream.drawImage(
                    pdImage,
                    request.getPositionX(),
                    request.getPositionY(),
                    request.getWidth(),
                    request.getHeight()
            );

            contentStream.close();

            // Create new version file
            String newFileName = UUID.randomUUID() + "_signed.pdf";
            Path newPath = Paths.get(uploadDir).resolve(newFileName);

            pdfDocument.save(newPath.toFile());
            pdfDocument.close();

            // Delete old file
            fileService.deleteFile(document.getFilePath());

            // Update document filePath + hash
            document.setFilePath(newFileName);
            document.setFileHash(fileService.calculateHash(newFileName));

            documentRepository.save(document);

            // Save signature metadata
            Signature signature = new Signature();
            signature.setDocument(document);
            signature.setSigningRequest(signingRequest);
            signature.setPageNumber(request.getPageNumber());
            signature.setSignedAt(LocalDateTime.now());

            signatureRepository.save(signature);

            // Mark signing request as signed
            signingRequest.setStatus(SigningRequestStatus.SIGNED);
            signingRequest.setSignedAt(LocalDateTime.now());
            signingRequestRepository.save(signingRequest);

            // Update document status
            documentService.updateDocumentStatus(document);

            // Audit log
            auditLogService.log(
                    document,
                    Action.SIGNED,
                    signingRequest.getRecipientEmail(),
                    "IP_ADDRESS"
            );

        } catch (IOException e) {
            throw new RuntimeException("Failed to apply signature", e);
        }
    }
}