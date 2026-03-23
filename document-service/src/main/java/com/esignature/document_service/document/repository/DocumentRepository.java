package com.esignature.document_service.document.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.esignature.document_service.document.entity.Document;



@Repository
public interface DocumentRepository extends  JpaRepository<Document, Long> {

    List<Document> findByOwnerEmail(String ownerEmail);

    Optional<Document> findById(Long Id);

}
