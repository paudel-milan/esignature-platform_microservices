package com.esignature.signing_service.signing.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.hibernate.validator.internal.util.stereotypes.Lazy;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.esignature.signing_service.common.service.AuditService;
import com.esignature.signing_service.common.service.EmailService;
import com.esignature.signing_service.util.SecurityUtil;

import lombok.RequiredArgsConstructor;

// import com.esignature.signing_service.document.entity.Document;
// import com.esignature.signing_service.document.repository.DocumentRepository;
import com.esignature.signing_service.signing.dto.AddSignerRequest;
import com.esignature.signing_service.signing.dto.DocumentDto;
import com.esignature.signing_service.signing.dto.DocumentUpdateEvent;
import com.esignature.signing_service.signing.entity.SignRequest;
import com.esignature.signing_service.signing.repository.SignRequestRepository;
// import com.esignature.signing_service.user.entity.User;
// import com.example.e_signature_Platform.user.repository.UserRepository;

import jakarta.transaction.Transactional;

import com.esignature.signing_service.common.service.EmailService;

import com.esignature.signing_service.signing.client.DocumentClient;

import lombok.*;



@Service
// @RequiredArgsConstructor

public class SigningService {

    // private final DocumentRepository documentRepository;
    // private final UserRepository userRepository;
    private final SignRequestRepository signRequestRepository;
    private final AuditService auditService;
    private final PdfSigningService pdfSigningService;
    private final SecurityUtil securityUtil;

    private final EmailService emailService;

    private final DocumentClient documentClient;

    // //Inject The Kafka template, to shout the doc status into the kafka, and whenever the dcoument-service looks to the msg it update the databse document table
    // @Lazy
    private final KafkaTemplate<String,Object> kafkaTemplate;

    // MANUAL CONSTRUCTOR
    public SigningService(
        SignRequestRepository signRequestRepository,
        AuditService auditService,
        PdfSigningService pdfSigningService,
        SecurityUtil securityUtil,
        EmailService emailService,
        DocumentClient documentClient,
        @org.springframework.context.annotation.Lazy KafkaTemplate<String, Object> kafkaTemplate // ADD @Lazy HERE
    ) {
        this.signRequestRepository = signRequestRepository;
        this.auditService = auditService;
        this.pdfSigningService = pdfSigningService;
        this.securityUtil = securityUtil;
        this.emailService = emailService;
        this.documentClient = documentClient;
        this.kafkaTemplate = kafkaTemplate;
    }



    public String addSigner(AddSignerRequest request){
        String email=securityUtil.getCurrentUserEmail();
        String token=UUID.randomUUID().toString();

        // User owner=userRepository.findByEmail(email).orElseThrow(()->new RuntimeException("User not found"));

        // Document document=documentRepository.findById(request.getDocumentId()).orElseThrow(()->new RuntimeException("Document not found"));
        // Here we are doing FeignCall to talk to document-service to get the document object using the document id
        DocumentDto document= documentClient.getDocumentById(request.getDocumentId());

        if(!document.getOwnerEmail().equals(email)){
            throw new RuntimeException("You are not the owner of this document");
        }

        SignRequest signRequest=SignRequest.builder().signerEmail(request.getSignerEmail()).documentId(document.getId()).signingToken(token).tokenExpiry(LocalDateTime.now().plusDays(2)).build();

        signRequestRepository.save(signRequest);

        emailService.sendEmail(request.getSignerEmail(),token);

        // document.setStatus("SENT");
        // documentRepository.save(document);

        //Instead of Documentrepo.update status we'll use Kafka shout
        // DocumentUpdateEvent event=new DocumentUpdateEvent(document.getId(),"SENT");
        DocumentUpdateEvent event=DocumentUpdateEvent.builder().documentId(document.getId()).status("SENT").build();
        kafkaTemplate.send("document-updates",event);

        return "Signer added successfully";
    }

    @Transactional(rollbackOn = Exception.class)
    public String signDocument(String token) throws Exception{
        SignRequest signRequest=signRequestRepository.findBySigningToken(token).orElseThrow(()->new RuntimeException("Invalid Signing Token"));

        if(signRequest.getTokenExpiry().isBefore(LocalDateTime.now())){
            throw new RuntimeException("Signing Link has expired.");
        }

        if(signRequest.getStatus().equals("SIGNED")){
            throw new RuntimeException("Document already signed.");
        }

        signRequest.setStatus("SIGNED");
        signRequest.setSignedAt(LocalDateTime.now());
        signRequestRepository.save(signRequest);


        DocumentDto document=documentClient.getDocumentById(signRequest.getDocumentId());

        String signedPath=pdfSigningService.signPdf(document.getFilePath());

        // document.setFilePath(signedPath);
        // documentRepository.save(document);

        List<SignRequest> allRequests=signRequestRepository.findByDocumentId(document.getId());

        boolean allSigned=allRequests.stream().allMatch(r->r.getStatus().equals("SIGNED"));

        String finalStatus=allSigned ? "SIGNED" : "Partially_Signed";

        DocumentUpdateEvent event=DocumentUpdateEvent.builder().documentId(document.getId()).status(finalStatus).filePath(signedPath).build();

        kafkaTemplate.send("document-updates",event);
        // if(allSigned){
        //     document.setStatus("SIGNED");
        //     documentRepository.save(document);
        // }

        auditService.log("Document_Signed",signRequest.getSignerEmail(),"SYSTEM",document.getId());

        return "Document signed successfully";
    }
}
