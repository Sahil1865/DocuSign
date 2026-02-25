package com.example.sahil.SignDocs.model;

import com.example.sahil.SignDocs.enums.Action;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "document_id", nullable = false)
    private Document document;

    @Enumerated(EnumType.STRING)
    private Action action;

    private String performedBy;

    private String ipAddress;

    private LocalDateTime timestamp;

    private String details;
}
