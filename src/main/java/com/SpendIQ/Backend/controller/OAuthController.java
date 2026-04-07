package com.SpendIQ.Backend.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.view.RedirectView;

import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth/oauth")
public class OAuthController {

    // Pattern 1: Redirect flow. The frontend navigates here, and Spring redirects to Google
    @GetMapping("/{provider}")
    public RedirectView initiateOAuthRedirect(@PathVariable String provider) {
        // Construct base URL from current request context
        String baseUrl = ServletUriComponentsBuilder.fromCurrentContextPath().toUriString();
        
        // We instruct Spring Security to start the OAuth2 flow for the specified provider (e.g., google)
        // Spring Security intercepts /oauth2/authorization/{provider} by default.
        return new RedirectView(baseUrl + "/oauth2/authorization/" + provider);
    }

    // Pattern 2: JSON URL flow. The frontend asks for the URL to redirect the user to.
    @GetMapping("/{provider}/url")
    public ResponseEntity<Map<String, String>> getOAuthUrl(@PathVariable String provider) {
        // Construct base URL from current request context
        String baseUrl = ServletUriComponentsBuilder.fromCurrentContextPath().toUriString();
        
        // Construct the URL where the user should be redirected to initiate the OAuth flow on the backend.
        // We point it back to our own backend's standard OAuth2 initiation endpoint.
        
        String authorizationUrl = baseUrl + "/oauth2/authorization/" + provider;
        
        Map<String, String> response = new HashMap<>();
        response.put("url", authorizationUrl);
        response.put("authorizationUrl", authorizationUrl);
        response.put("authorization_url", authorizationUrl);
        
        return ResponseEntity.ok(response);
    }
}
