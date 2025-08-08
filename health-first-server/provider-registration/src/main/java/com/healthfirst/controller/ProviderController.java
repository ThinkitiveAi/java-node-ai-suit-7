package com.healthfirst.controller;

import com.healthfirst.dto.ProviderRegistrationRequest;
import com.healthfirst.dto.ProviderResponseDTO;
import com.healthfirst.service.ProviderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/provider")
@RequiredArgsConstructor
public class ProviderController {
    private final ProviderService providerService;

    @PostMapping("/register")
    public ResponseEntity<?> registerProvider(@Valid @RequestBody ProviderRegistrationRequest request) {
        ProviderResponseDTO responseDTO = providerService.registerProvider(request);
        Map<String, Object> data = new HashMap<>();
        data.put("provider_id", responseDTO.getProviderId());
        data.put("email", responseDTO.getEmail());
        data.put("verification_status", responseDTO.getVerificationStatus());
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Provider registered successfully. Verification email sent.");
        response.put("data", data);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
} 