package com.example.hostel_management.controller;

import com.example.hostel_management.service.TokenService;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.view.RedirectView;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@Slf4j
public class OAuthController {

    @Value("${spring.security.oauth2.client.registration.google.client-id}")
    private String clientId;

    @Value("${spring.security.oauth2.client.registration.google.redirect-uri}")
    private String redirectUri;

    private final TokenService tokenService;

    @GetMapping("/login")
    public RedirectView login() {
        String scope = "openid email profile";
        String responseType = "code";
        String state = "random_state_string"; // In production, use a secure random string

        String authUrl = String.format(
            "https://accounts.google.com/o/oauth2/v2/auth?client_id=%s&redirect_uri=%s&response_type=%s&scope=%s&state=%s&access_type=offline&prompt=consent",
            URLEncoder.encode(clientId, StandardCharsets.UTF_8),
            URLEncoder.encode(redirectUri, StandardCharsets.UTF_8),
            responseType,
            URLEncoder.encode(scope, StandardCharsets.UTF_8),
            state
        );

        return new RedirectView(authUrl);
    }

    @GetMapping("/oauth2/callback")
    public RedirectView callback(
            @RequestParam(required = false) String code,
            @RequestParam(required = false) String error,
            HttpServletRequest request,
            HttpServletResponse response) throws IOException {

        if (error != null) {
            log.error("OAuth error: {}", error);
            return new RedirectView("http://localhost:3000/login?error=" + error);
        }

        if (code == null || code.isEmpty()) {
            log.error("No authorization code received");
            return new RedirectView("http://localhost:3000/login?error=no_code");
        }

        // Exchange authorization code for tokens
        Map<String, String> tokens = tokenService.exchangeCode(code);

        if (tokens == null || tokens.isEmpty()) {
            log.error("Failed to exchange authorization code for tokens");
            return new RedirectView("http://localhost:3000/login?error=token_exchange_failed");
        }

        // Extract and validate email from ID token
        String idToken = tokens.get("id_token");
        JsonNode tokenInfo = tokenService.getTokenInfo(idToken);
        
        if (tokenInfo == null) {
            log.error("Failed to get token info");
            return new RedirectView("http://localhost:3000/login?error=token_info_failed");
        }

        // Check if email exists and starts with "employee"
        if (!tokenInfo.has("email")) {
            log.error("Email not found in token");
            return new RedirectView("http://localhost:3000/login?error=email_not_found");
        }

        String email = tokenInfo.get("email").asText().toLowerCase();
        if (!email.startsWith("employee")) {
            log.warn("Access denied for email: {} (does not start with 'employee')", email);
            return new RedirectView("http://localhost:3000/login?error=access_denied&message=" + 
                URLEncoder.encode("Access restricted to employee emails only", StandardCharsets.UTF_8));
        }

        log.info("OAuth login successful for employee email: {}", email);

        // Store tokens in session
        HttpSession session = request.getSession();
        session.setAttribute("access_token", tokens.get("access_token"));
        if (tokens.containsKey("refresh_token")) {
            session.setAttribute("refresh_token", tokens.get("refresh_token"));
        }

        // Store ID token in HTTP-only cookie
        Cookie idTokenCookie = new Cookie("id_token", idToken);
        idTokenCookie.setHttpOnly(true);
        idTokenCookie.setSecure(false); // Set to true in production with HTTPS
        idTokenCookie.setPath("/");
        idTokenCookie.setMaxAge(60 * 60 * 24 * 7); // 7 days
        response.addCookie(idTokenCookie);

        // Redirect to frontend homepage
        return new RedirectView("http://localhost:3000/");
    }

    @GetMapping("/api/auth/user")
    public ResponseEntity<?> getCurrentUser(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        String idToken = null;

        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if ("id_token".equals(cookie.getName())) {
                    idToken = cookie.getValue();
                    break;
                }
            }
        }

        if (idToken == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Not authenticated");
        }

        // Validate token
        if (!tokenService.validateIdToken(idToken)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid token");
        }

        // Get user info from token
        JsonNode tokenInfo = tokenService.getTokenInfo(idToken);
        if (tokenInfo != null) {
            return ResponseEntity.ok(tokenInfo);
        }

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Unable to get user info");
    }

    @PostMapping("/signout")
    public ResponseEntity<?> signout(HttpServletRequest request, HttpServletResponse response) {
        // Delete ID token cookie
        Cookie idTokenCookie = new Cookie("id_token", "");
        idTokenCookie.setHttpOnly(true);
        idTokenCookie.setPath("/");
        idTokenCookie.setMaxAge(0);
        response.addCookie(idTokenCookie);

        // Invalidate session (removes access_token and refresh_token)
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }

        return ResponseEntity.ok("Logged out successfully");
    }
}

