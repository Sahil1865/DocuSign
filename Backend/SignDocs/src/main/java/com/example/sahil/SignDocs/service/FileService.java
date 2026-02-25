package com.example.sahil.SignDocs.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FileService {

    @Value("${file.upload-dir}")
    private String uploadDir;

    // ==============================
    // STORE FILE
    // ==============================

    public String storeFile(MultipartFile file) {

        try {

            if (file.isEmpty()) {
                throw new RuntimeException("File is empty.");
            }

            String originalFileName = file.getOriginalFilename();

            if (originalFileName == null || !originalFileName.endsWith(".pdf")) {
                throw new RuntimeException("Only PDF files are allowed.");
            }

            String cleanedFileName =
                    UUID.randomUUID() + "_" + originalFileName.replaceAll("\\s+", "_");

            Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
            Files.createDirectories(uploadPath);

            Path targetLocation = uploadPath.resolve(cleanedFileName);

            Files.copy(file.getInputStream(), targetLocation,
                    StandardCopyOption.REPLACE_EXISTING);

            return cleanedFileName;

        } catch (IOException ex) {
            throw new RuntimeException("Could not store file.", ex);
        }
    }

    // ==============================
    // LOAD FILE
    // ==============================

    public Resource loadFile(String fileName) {

        try {

            Path filePath = Paths.get(uploadDir)
                    .toAbsolutePath()
                    .normalize()
                    .resolve(fileName);

            Resource resource = new UrlResource(filePath.toUri());

            if (resource.exists()) {
                return resource;
            } else {
                throw new RuntimeException("File not found.");
            }

        } catch (MalformedURLException ex) {
            throw new RuntimeException("File not found.", ex);
        }
    }

    // ==============================
    // CALCULATE SHA-256 HASH
    // ==============================

    public String calculateHash(String fileName) {

        try {

            Path filePath = Paths.get(uploadDir)
                    .toAbsolutePath()
                    .normalize()
                    .resolve(fileName);

            byte[] fileBytes = Files.readAllBytes(filePath);

            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(fileBytes);

            return Base64.getEncoder().encodeToString(hashBytes);

        } catch (IOException | NoSuchAlgorithmException e) {
            throw new RuntimeException("Could not calculate file hash.", e);
        }
    }

    // ==============================
    // DELETE FILE (OPTIONAL)
    // ==============================

    public void deleteFile(String fileName) {

        try {
            Path filePath = Paths.get(uploadDir)
                    .toAbsolutePath()
                    .normalize()
                    .resolve(fileName);

            Files.deleteIfExists(filePath);

        } catch (IOException e) {
            throw new RuntimeException("Could not delete file.", e);
        }
    }
}