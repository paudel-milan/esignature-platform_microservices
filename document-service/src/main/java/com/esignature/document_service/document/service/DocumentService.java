package com.esignature.document_service.document.service;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.esignature.document_service.document.dto.DocumentResponse;
import com.esignature.document_service.document.entity.Document;
import com.esignature.document_service.document.repository.DocumentRepository;
import com.esignature.document_service.document.util.SecurityUtil;
import com.esignature.document_service.storage.StorageService;

import lombok.RequiredArgsConstructor;


@Service
@RequiredArgsConstructor
public class DocumentService {


    private final DocumentRepository documentRepository;
    private final StorageService storageService;

    public DocumentResponse upload(String title,MultipartFile file) throws IOException, Exception{
        // String email=SecurityUtil.getCurrentUserEmail();

        String userEmail=SecurityUtil.getCurrentUserEmail();

        // Path uploadPath = Paths.get("uploads").toAbsolutePath().normalize();
        
        // if (!Files.exists(uploadPath)) {
        //     Files.createDirectories(uploadPath);
        // }

        // String fileName = file.getOriginalFilename();
        // Path filePath = uploadPath.resolve(fileName);

        String objectName= storageService.upload(file);
        

        Document document=Document.builder().title(title).filePath(objectName).ownerEmail(userEmail).status("UPLOADED").build();

        documentRepository.save(document);

        return new DocumentResponse(
            document.getId(),
            document.getTitle(),
            document.getStatus()
        );
    }



    public List<DocumentResponse> getMyDocuments(){
        String email=SecurityUtil.getCurrentUserEmail();

        return documentRepository.findByOwnerEmail(email).stream().map(doc->new DocumentResponse(doc.getId(),doc.getTitle(),doc.getStatus())).collect(Collectors.toList());

    }
}
