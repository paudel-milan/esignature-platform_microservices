package com.esignature.signing_service.signing.dto;
import lombok.Data;

@Data
public class AddSignerRequest {
    private Long documentId;
    private String signerEmail;
}
