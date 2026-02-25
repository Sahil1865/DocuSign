package com.example.sahil.SignDocs.repository;

import com.example.sahil.SignDocs.enums.DocumentStatus;
import com.example.sahil.SignDocs.model.Document;
import com.example.sahil.SignDocs.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DocumentRepository extends JpaRepository<Document, Long> {
    List<Document> findByOwner(User owner);
    List<Document> findByOwnerAndStatus(User owner, DocumentStatus status);
}
