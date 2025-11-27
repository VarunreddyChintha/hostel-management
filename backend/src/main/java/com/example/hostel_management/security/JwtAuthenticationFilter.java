package com.example.hostel_management.security;

import com.example.hostel_management.service.TokenService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final TokenService tokenService;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        // Skip authentication for public endpoints
        String path = request.getRequestURI();
        if (path.startsWith("/login") || 
            path.startsWith("/oauth2/callback") || 
            path.startsWith("/signout") ||
            path.startsWith("/swagger-ui") ||
            path.startsWith("/v3/api-docs") ||
            path.startsWith("/error")) {
            filterChain.doFilter(request, response);
            return;
        }

        // Extract ID token from cookie or Authorization header
        String idToken = extractToken(request);

        if (idToken == null || idToken.isEmpty()) {
            log.debug("No ID token found in request");
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("{\"error\":\"Unauthorized\",\"message\":\"No authentication token provided\"}");
            return;
        }

        // Validate token with Google
        if (!tokenService.validateIdToken(idToken)) {
            log.warn("Invalid ID token");
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("{\"error\":\"Unauthorized\",\"message\":\"Invalid or expired token\"}");
            return;
        }

        // Extract and validate email from token
        com.fasterxml.jackson.databind.JsonNode tokenInfo = tokenService.getTokenInfo(idToken);
        if (tokenInfo == null || !tokenInfo.has("email")) {
            log.warn("Email not found in token");
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("{\"error\":\"Unauthorized\",\"message\":\"Email not found in token\"}");
            return;
        }

        String email = tokenInfo.get("email").asText().toLowerCase();
        if (!email.startsWith("employee")) {
            log.warn("Access denied for email: {} (does not start with 'employee')", email);
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.getWriter().write("{\"error\":\"Forbidden\",\"message\":\"Access restricted to employee emails only\"}");
            return;
        }

        // Token is valid and email is authorized, set authentication
        List<SimpleGrantedAuthority> authorities = Collections.singletonList(
            new SimpleGrantedAuthority("ROLE_EMPLOYEE")
        );

        UsernamePasswordAuthenticationToken authentication = 
            new UsernamePasswordAuthenticationToken(email, idToken, authorities);

        SecurityContextHolder.getContext().setAuthentication(authentication);

        filterChain.doFilter(request, response);
    }

    private String extractToken(HttpServletRequest request) {
        // First, try to get from cookie
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if ("id_token".equals(cookie.getName())) {
                    return cookie.getValue();
                }
            }
        }

        // Fallback to Authorization header
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }

        return null;
    }
}

