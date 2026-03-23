package com.esignature.document_service.document.dto;

import lombok.*;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor

public class DocumentUpdateEvent {

    private Long documentId;
    private String status;
    private String filePath;
}
