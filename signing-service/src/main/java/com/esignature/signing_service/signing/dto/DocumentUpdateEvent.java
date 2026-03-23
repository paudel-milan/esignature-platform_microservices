package com.esignature.signing_service.signing.dto;

import lombok.*;
import lombok.AllArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor

public class DocumentUpdateEvent {

    private Long documentId;
    private String status;
    private String filePath;
}
