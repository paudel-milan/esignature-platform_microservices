package com.esignature.auth_service.auth.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.esignature.auth_service.auth.dto.LoginRequest;
import com.esignature.auth_service.auth.dto.LoginResponse;
import com.esignature.auth_service.auth.dto.RegisterRequest;
import com.esignature.auth_service.user.entity.User;
import com.esignature.auth_service.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;


@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public String register(RegisterRequest request){
        if(userRepository.findByEmail(request.getEmail()).isPresent()){
            throw new RuntimeException("Email already exists.");
        }

        User user=User.builder().name(request.getName()).email(request.getEmail()).password(passwordEncoder.encode(request.getPassword())).role("USER").build();

        userRepository.save(user);

        return "User Registered Successfully.";
    }
    
    public LoginResponse login(LoginRequest request){
        User user=userRepository.findByEmail(request.getEmail()).orElseThrow(()->new RuntimeException("User not found!"));

        if(!passwordEncoder.matches(request.getPassword(),user.getPassword())){
            throw new RuntimeException("Invalid credentials!");
        }

        String token=jwtService.generateToken(user.getEmail());

        return new LoginResponse(token,user.getEmail(),user.getRole());
    }
    
}
