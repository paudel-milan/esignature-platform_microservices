package com.esignature.document_service.storage;


import org.springframework.stereotype.Service;

import io.minio.GetObjectArgs;
import io.minio.MinioClient;
import lombok.RequiredArgsConstructor;

import org.springframework.web.multipart.MultipartFile;

import com.esignature.document_service.storage.MinioConfig;

import java.io.InputStream;
import java.util.UUID;

import io.minio.PutObjectArgs;



@Service
@RequiredArgsConstructor

public class StorageService {

    private final MinioClient minioClient;
    private final MinioConfig minioConfig;

    private static final String BUCKET="documents";

    public String upload(MultipartFile file) throws Exception{
        String objectName=UUID.randomUUID() + "_" + file.getOriginalFilename();
        return upload(file,objectName);
    }

    public String upload(MultipartFile file,String objectName) throws Exception{

        minioClient.putObject(
            PutObjectArgs.builder().bucket(minioConfig.getBucket()).object(objectName).stream(file.getInputStream(),file.getSize(),-1).contentType(file.getContentType()).build()
        );
        return objectName;
        
    }   

    public InputStream download(String objectName) throws Exception{
        return minioClient.getObject(
            GetObjectArgs.builder().bucket(minioConfig.getBucket()).object(objectName).build()
        );
    }
}
