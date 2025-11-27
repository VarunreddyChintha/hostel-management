package com.example.hostel_management.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class TokenService {

    @Value("${spring.security.oauth2.client.registration.google.client-id}")
    private String clientId;

    @Value("${spring.security.oauth2.client.registration.google.client-secret}")
    private String clientSecret;

    @Value("${spring.security.oauth2.client.registration.google.redirect-uri}")
    private String redirectUri;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public Map<String, String> exchangeCode(String code) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

            MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
            body.add("code", code);
            body.add("client_id", clientId);
            body.add("client_secret", clientSecret);
            body.add("redirect_uri", redirectUri);
            body.add("grant_type", "authorization_code");

            HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(body, headers);

            ResponseEntity<String> response = restTemplate.postForEntity(
                "https://oauth2.googleapis.com/token",
                request,
                String.class
            );

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JsonNode jsonNode = objectMapper.readTree(response.getBody());
                
                Map<String, String> tokens = new HashMap<>();
                tokens.put("access_token", jsonNode.get("access_token").asText());
                tokens.put("id_token", jsonNode.get("id_token").asText());
                
                if (jsonNode.has("refresh_token")) {
                    tokens.put("refresh_token", jsonNode.get("refresh_token").asText());
                }

                return tokens;
            }
        } catch (Exception e) {
            log.error("Error exchanging authorization code for tokens", e);
        }
        return null;
    }

    public boolean validateIdToken(String idToken) {
        try {
            String url = "https://oauth2.googleapis.com/tokeninfo?id_token=" + idToken;
            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JsonNode jsonNode = objectMapper.readTree(response.getBody());
                
                // Validate client ID
                String aud = jsonNode.get("aud").asText();
                if (!aud.equals(clientId)) {
                    log.warn("Token audience mismatch: expected {}, got {}", clientId, aud);
                    return false;
                }

                // Check expiry (Google already validates this, but we can double-check)
                if (jsonNode.has("exp")) {
                    long exp = jsonNode.get("exp").asLong();
                    long now = System.currentTimeMillis() / 1000;
                    if (exp < now) {
                        log.warn("Token has expired");
                        return false;
                    }
                }

                return true;
            }
        } catch (Exception e) {
            log.error("Error validating ID token", e);
        }
        return false;
    }

    public boolean validateAccessToken(String accessToken) {
        try {
            String url = "https://oauth2.googleapis.com/tokeninfo?access_token=" + accessToken;
            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JsonNode jsonNode = objectMapper.readTree(response.getBody());
                
                // Validate client ID
                if (jsonNode.has("aud")) {
                    String aud = jsonNode.get("aud").asText();
                    if (!aud.equals(clientId)) {
                        log.warn("Access token audience mismatch: expected {}, got {}", clientId, aud);
                        return false;
                    }
                }

                // Check expiry
                if (jsonNode.has("expires_in")) {
                    // Google returns expires_in in seconds
                    return true; // If Google says it's valid, it's valid
                }

                return true;
            }
        } catch (Exception e) {
            log.error("Error validating access token", e);
        }
        return false;
    }

    public JsonNode getTokenInfo(String idToken) {
        try {
            String url = "https://oauth2.googleapis.com/tokeninfo?id_token=" + idToken;
            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                return objectMapper.readTree(response.getBody());
            }
        } catch (Exception e) {
            log.error("Error getting token info", e);
        }
        return null;
    }
}

