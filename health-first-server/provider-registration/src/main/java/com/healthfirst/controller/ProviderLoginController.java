package com.healthfirst.controller;

import com.healthfirst.dto.ProviderLoginRequest;
import com.healthfirst.dto.ProviderLoginResponse;
import com.healthfirst.service.ProviderLoginService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/provider")
public class ProviderLoginController {
    private final ProviderLoginService providerLoginService;
    public ProviderLoginController(ProviderLoginService providerLoginService) {
        this.providerLoginService = providerLoginService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody ProviderLoginRequest request) {
        ProviderLoginResponse response = providerLoginService.login(request);
        Map<String, Object> data = new HashMap<>();
        data.put("access_token", response.getAccessToken());
        data.put("expires_in", response.getExpiresIn());
        data.put("token_type", response.getTokenType());
        data.put("provider", response.getProvider());
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "Login successful");
        result.put("data", data);
        return ResponseEntity.ok(result);
    }
} 