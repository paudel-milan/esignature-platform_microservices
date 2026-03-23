package com.esignature.auth_service.auth.filter;

import java.io.IOException;
import java.util.*;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.esignature.auth_service.auth.service.JwtService;
import com.esignature.auth_service.user.entity.User;
import com.esignature.auth_service.user.repository.UserRepository;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final JwtService jwtService;
    private final UserRepository userRepository;

    //The use  of JWT token, is that, when one user log in then it generates the token, which is used for every request,it is stateless.

    @Override
    protected void doFilterInternal(HttpServletRequest request,HttpServletResponse response,FilterChain filterChain) throws ServletException,IOException{
        
        String authHeader=request.getHeader("Authorization");
        if(authHeader==null || !authHeader.startsWith(("Bearer "))){
            filterChain.doFilter(request, response);
            return;
        }

        String token=authHeader.substring(7);
        String email=jwtService.extractEmail(token);

        User user=userRepository.findByEmail(email).orElse(null);

        if(user!=null){
            List<SimpleGrantedAuthority> authorities=List.of(new SimpleGrantedAuthority("ROLE_"+user.getRole()));
            UsernamePasswordAuthenticationToken authentication=new UsernamePasswordAuthenticationToken(user.getEmail(),null,authorities);

            SecurityContextHolder.getContext().setAuthentication(authentication);
        }
        filterChain.doFilter(request, response);
    }

}
