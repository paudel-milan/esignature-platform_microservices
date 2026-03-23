package com.esignature.document_service.document.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class DocumentResponse {

    private Long id;
    private String title;
    private String status;
}
