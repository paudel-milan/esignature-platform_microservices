package com.esignature.signing_service.common.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;


@Service
@RequiredArgsConstructor
public class EmailService {

    @Autowired
    private final JavaMailSender mailSender;

    @Value("${app.baseUrl}")    
    private String baseUrl;

    public void sendEmail(String to,String token){

        try{
            String signingLink=baseUrl+"/api/v1/signing/signDocument?token="+token;

            SimpleMailMessage message=new SimpleMailMessage();
            message.setTo(to);
            message.setSubject("Document Signing Request:");
            message.setText("You have been requested to sign a document. Please click the link below to sign:\n"+signingLink);

            mailSender.send(message);
        }catch(Exception e){
            System.err.println("Failed to send email: " + e.getMessage());
        }

    }
}   
