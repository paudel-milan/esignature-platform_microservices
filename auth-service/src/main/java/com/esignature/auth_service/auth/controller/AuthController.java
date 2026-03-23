package com.esignature.auth_service.auth.controller; 

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// Updated imports to match your project directory structure
import com.esignature.auth_service.auth.dto.LoginRequest;
import com.esignature.auth_service.auth.dto.LoginResponse;
import com.esignature.auth_service.auth.dto.RegisterRequest;
import com.esignature.auth_service.auth.service.AuthService;

import lombok.RequiredArgsConstructor;


@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @GetMapping("/hello")
    public String hello(){
        return "Hello, World!";
    }

    @PostMapping("/register")
    public String register(@RequestBody RegisterRequest request){
        return authService.register(request);
    }

    @PostMapping("/login")
    public LoginResponse login(@RequestBody LoginRequest request){
        return authService.login(request);
    }
}


