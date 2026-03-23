package com.esignature.signing_service.signing.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.esignature.signing_service.signing.dto.AddSignerRequest;
import com.esignature.signing_service.signing.service.SigningService;
import org.springframework.web.bind.annotation.GetMapping;


import lombok.RequiredArgsConstructor;


@RestController
@RequestMapping("/api/v1/signing")
@RequiredArgsConstructor
public class SigningController {

    private final SigningService signingService;

    @PostMapping("/addSigner")
    public String  addSigner(@RequestBody AddSignerRequest request){
        return signingService.addSigner(request);   
    }

    @PostMapping("/signDocument")
    public String signDocument(@RequestParam String token) throws Exception{
        return signingService.signDocument(token);
    }

    @GetMapping("/hello")
    public String hello(){
        return "Hello, Just check!";
    }
}
    