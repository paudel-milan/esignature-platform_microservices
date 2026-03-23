package com.esignature.document_service.document.controller;


import java.io.IOException;
import java.io.InputStream;
import java.util.List;

import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.esignature.document_service.document.dto.DocumentResponse;
import com.esignature.document_service.document.entity.Document;
import com.esignature.document_service.document.repository.DocumentRepository;
import com.esignature.document_service.document.service.DocumentService;
import com.esignature.document_service.storage.StorageService;

import lombok.RequiredArgsConstructor; 


@RestController
@RequestMapping("/api/v1/documents")
@RequiredArgsConstructor
public class DocumentController {

    private final DocumentService documentService;
    private final StorageService storageService;
    private final DocumentRepository documentRepository;

    @GetMapping("/{id}")
    public Document getDocumentById(@PathVariable("id") Long id){
        return documentRepository.findById(id).orElseThrow(()-> new RuntimeException("Document not found!"));
    }

    @PostMapping("/upload")
    public DocumentResponse upload(@RequestParam String title,@RequestParam MultipartFile file) throws IOException, Exception{
        return documentService.upload(title,file);
    }

    @GetMapping("/myDocuments")
    public List<DocumentResponse> getMyDocuments(){
        return documentService.getMyDocuments();
    }

    // @GetMapping("/{id}/download")
    // public ResponseEntity<?> downloadDoc(@PathVariable Long id){
    //     //To get doc metadata from db to find minio path

    //     try{
    //         Document doc=documentRepository.findById(id).orElseThrow(()->new RuntimeException("Document not fouud with ID: "+id));

    //         InputStream is=storageService.download(doc.getFilePath());
    //         Resource res=new InputStreamResource(is);

    //         return ResponseEntity.ok()
    //             .contentType(MediaType.APPLICATION_PDF)
    //             .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + doc.getTitle() + "\"")
    //             .body(res);
                
    //     }catch(Exception e){
    //         return ResponseEntity.status(500).body("Error downloading file: "+e.getMessage());
    //     }
        
    // }

    @GetMapping("/download/{id}")
    public ResponseEntity<InputStreamResource> download(@PathVariable Long id) throws Exception {

        Document doc = documentRepository.findById(id)
                .orElseThrow();

        InputStream stream = storageService.download(doc.getFilePath());

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"document.pdf\"")
                .body(new InputStreamResource(stream));
    }

    @GetMapping(value = "/download-internal", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<InputStreamResource> downloadFile(@RequestParam String path) throws Exception{
        InputStream stream=storageService.download(path);
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF).body(new InputStreamResource(stream));

    }

    @PostMapping(value = "/upload-signed", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Void> uploadSignedFile(@RequestPart("file") MultipartFile file, @RequestParam String path) throws Exception{
        storageService.upload(file, path);
        return ResponseEntity.ok().build();
    }
}
