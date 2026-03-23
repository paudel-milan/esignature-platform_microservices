package com.esignature.signing_service.common.service;

import org.springframework.stereotype.Service;

import com.esignature.signing_service.common.entity.AuditLog;
import com.esignature.signing_service.common.repository.AuditLogRepository;
// import com.esignature.signing_service.document.entity.Document;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    public void log(String action,String actorEmail,String ipAddress,Long documentId){
        AuditLog log=AuditLog.builder().action(action).actorEmail(actorEmail).ipAddress(ipAddress).documentId(documentId).build();
        auditLogRepository.save(log);   

    }
}
