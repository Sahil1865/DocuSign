package com.example.sahil.SignDocs.dto;

import lombok.Data;

@Data
public class SignatureRequest {
    private int pageNumber;

    private float positionX;
    private float positionY;

    private float width;
    private float height;

    private String base64SignatureImage;
}
