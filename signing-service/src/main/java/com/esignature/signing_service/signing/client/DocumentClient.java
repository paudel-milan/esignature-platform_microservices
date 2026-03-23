package com.esignature.signing_service.signing.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.MediaType;


import com.esignature.signing_service.signing.dto.DocumentDto;

import feign.Response;

// @FeignClient(name="document-service" , url="http://localhost:8082")
@FeignClient(name = "document-service", url = "http://document-service:8080")
public interface DocumentClient {

    @GetMapping("/api/v1/documents/{id}")
    DocumentDto getDocumentById(@PathVariable Long id);

    @GetMapping(value= "/api/v1/documents/download-internal" ,produces = MediaType.APPLICATION_PDF_VALUE)
    Response downloadFile(@RequestParam String path);

    @PostMapping(value = "/api/v1/documents/upload-signed", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    Response uploadSignedFile(@RequestPart("file") MultipartFile file, @RequestParam("path") String path);
}
