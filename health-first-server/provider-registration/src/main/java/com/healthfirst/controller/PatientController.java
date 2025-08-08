package com.healthfirst.controller;

import com.healthfirst.dto.PatientLoginRequest;
import com.healthfirst.dto.PatientLoginResponse;
import com.healthfirst.dto.PatientRegistrationRequest;
import com.healthfirst.dto.PatientRegistrationResponse;
import com.healthfirst.service.PatientLoginService;
import com.healthfirst.service.PatientService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/patient")
public class PatientController {
    private final PatientService patientService;
    private final PatientLoginService patientLoginService;
    
    public PatientController(PatientService patientService, PatientLoginService patientLoginService) {
        this.patientService = patientService;
        this.patientLoginService = patientLoginService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody PatientRegistrationRequest request) {
        PatientRegistrationResponse response = patientService.register(request);
        Map<String, Object> data = new HashMap<>();
        data.put("patient_id", response.getPatientId());
        data.put("email", response.getEmail());
        data.put("phone_number", response.getPhoneNumber());
        data.put("email_verified", response.isEmailVerified());
        data.put("phone_verified", response.isPhoneVerified());
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "Patient registered successfully. Verification email sent.");
        result.put("data", data);
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody PatientLoginRequest request) {
        PatientLoginResponse response = patientLoginService.login(request);
        Map<String, Object> data = new HashMap<>();
        data.put("access_token", response.getAccessToken());
        data.put("expires_in", response.getExpiresIn());
        data.put("token_type", response.getTokenType());
        data.put("patient", response.getPatient());
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "Login successful");
        result.put("data", data);
        return ResponseEntity.ok(result);
    }
} 