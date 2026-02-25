package com.example.sahil.SignDocs.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class SignatureResponse {
    private Long id;
    private int pageNumber;
    private float positionX;
    private float positionY;
    private float width;
    private float height;
    private LocalDateTime signedAt;
    private Long signingRequestId;
}
