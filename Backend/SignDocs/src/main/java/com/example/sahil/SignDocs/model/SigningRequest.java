package com.example.sahil.SignDocs.model;

import com.example.sahil.SignDocs.enums.SigningRequestStatus;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import lombok.Getter;
import lombok.Setter;
import org.antlr.v4.runtime.Token;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.List;

@Table(indexes = {
        @Index(name = "idx_token", columnList = "token"),
        @Index(name = "idx_status_expiry", columnList = "status, expiresAt")
})
@Entity @Getter @Setter
public class SigningRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "document_id")
    private Document document;

    @Column(unique = true)
    private String token;

    @Email
    private String recipientEmail;

    @Enumerated(EnumType.STRING)
    private SigningRequestStatus status;

    @Column(nullable = false, updatable = false)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy hh:mm a")
    private LocalDateTime expiresAt;

    @Column(updatable = false)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy hh:mm a")
    private LocalDateTime signedAt;

    private String ipAddress;

    @OneToMany(mappedBy = "signingRequest",cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Signature> signatures;
}
