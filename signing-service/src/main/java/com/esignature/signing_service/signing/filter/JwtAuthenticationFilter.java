package com.esignature.signing_service.signing.filter;

import java.io.IOException;
import java.util.*;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.esignature.signing_service.signing.service.JwtService;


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

    //The use  of JWT token, is that, when one user log in then it generates the token, which is used for every request,it is stateless.

    @Override
    protected void doFilterInternal(HttpServletRequest request,HttpServletResponse response,FilterChain filterChain) throws ServletException,IOException{
        
        String authHeader=request.getHeader("Authorization");
        if(authHeader==null || !authHeader.startsWith(("Bearer "))){
            filterChain.doFilter(request, response);
            return;
        }

        String token=authHeader.substring(7);

        try{
            String email=jwtService.extractEmail(token);


            if(email!=null  && SecurityContextHolder.getContext().getAuthentication()==null){
                //Since we haven't used Role based thing in any of api endpoints so for now lets not keep it, else if we want then we need to add the role in jwt and extract it from jwt like email
                List<SimpleGrantedAuthority> authorities=List.of(new SimpleGrantedAuthority("ROLE_USER"));
                UsernamePasswordAuthenticationToken authentication=new UsernamePasswordAuthenticationToken(email,token,authorities);

                // Explicitly set details (standard practice)
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        }catch(Exception e){
            logger.error("Could not set user authentication in security context", e);
        }


        filterChain.doFilter(request, response);
    }
}

