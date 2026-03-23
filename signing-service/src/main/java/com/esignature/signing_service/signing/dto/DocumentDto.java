package com.esignature.signing_service.signing.dto;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import lombok.Data;

@Data
public class DocumentDto {
    private Long id;

    private String title;

    private String filePath;

    private String status;

    private LocalDateTime createdAt;
    
    private String ownerEmail;
}
