package com.ssafy.applymate.global.security;

import java.io.IOException;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

    	// Authorization 헤더에서 토큰 추출
        String bearer = request.getHeader("Authorization");
        String token = null;
        
        if (bearer != null && bearer.startsWith("Bearer ")) token = bearer.substring(7);
    	
        System.out.println("Authorization header = " + bearer);
        System.out.println("token valid = " + (token != null && jwtUtil.isValid(token)));

        
        if (token != null && jwtUtil.isValid(token)) {
            Long userId = jwtUtil.getUserId(token);
            String role = jwtUtil.getRole(token);

            System.out.println("userId = " + userId);
            System.out.println("role = " + role);
            
            CustomUserDetails userDetails = CustomUserDetails.fromToken(userId, role);

            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
            
            System.out.println("authorities = " + userDetails.getAuthorities());

            SecurityContextHolder.getContext().setAuthentication(authentication);
            SecurityContextHolder.getContext().setAuthentication(authentication);

            System.out.println("isAuthenticated = " 
                    + SecurityContextHolder.getContext().getAuthentication().isAuthenticated());
            System.out.println("context authorities = " 
                    + SecurityContextHolder.getContext().getAuthentication().getAuthorities());
            System.out.println("request uri = " + request.getRequestURI());
        }

        filterChain.doFilter(request, response);
    }
}