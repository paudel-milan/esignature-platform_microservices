package com.esignature.document_service.document.service;

import org.springframework.kafka.annotation.KafkaListener; // Add this
import org.springframework.stereotype.Service;
import com.esignature.document_service.document.dto.DocumentUpdateEvent;
import com.esignature.document_service.document.entity.Document;
import com.esignature.document_service.document.repository.DocumentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j // Useful for debugging
public class DocumentEventListener {

    private final DocumentRepository documentRepository; // Must be final for @RequiredArgsConstructor

    @KafkaListener(topics = "document-updates", groupId = "document-group")
    public void handleDocumentUpdate(DocumentUpdateEvent event) {
        log.info("Kafka Message Received: Updating Document {} to status {}", event.getDocumentId(), event.getStatus());
        
        try {
            Document doc = documentRepository.findById(event.getDocumentId())
                .orElseThrow(() -> new RuntimeException("Document Not found"));

            doc.setStatus(event.getStatus());
            
            // If the event contains a new file path (from the signed PDF), update it
            if (event.getFilePath() != null) {
                doc.setFilePath(event.getFilePath());
            }

            documentRepository.save(doc);
            log.info("Successfully updated database for Document ID: {}", event.getDocumentId());
            
        } catch (Exception e) {
            log.error("Failed to update document via Kafka: {}", e.getMessage());
        }
    }
}