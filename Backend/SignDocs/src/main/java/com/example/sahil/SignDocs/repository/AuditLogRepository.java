package com.example.sahil.SignDocs.repository;

import com.example.sahil.SignDocs.model.AuditLog;
import com.example.sahil.SignDocs.model.Document;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    List<AuditLog> findByDocumentOrderByTimestampAsc(Document document);
}

