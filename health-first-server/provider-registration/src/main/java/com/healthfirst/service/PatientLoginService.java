package com.healthfirst.service;

import com.healthfirst.dto.PatientLoginRequest;
import com.healthfirst.dto.PatientLoginResponse;
import com.healthfirst.dto.PatientLoginResponse.PatientProfile;
import com.healthfirst.exception.InvalidCredentialsException;
import com.healthfirst.model.Patient;
import com.healthfirst.repository.PatientRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
public class PatientLoginService {
    private final PatientRepository patientRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    public PatientLoginService(PatientRepository patientRepository, BCryptPasswordEncoder passwordEncoder, JwtTokenProvider jwtTokenProvider) {
        this.patientRepository = patientRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    public PatientLoginResponse login(PatientLoginRequest request) {
        Optional<Patient> patientOpt = patientRepository.findByEmail(request.getEmail());
        if (patientOpt.isEmpty()) {
            throw new InvalidCredentialsException();
        }
        Patient patient = patientOpt.get();
        if (!passwordEncoder.matches(request.getPassword(), patient.getPasswordHash())) {
            throw new InvalidCredentialsException();
        }
        if (!Boolean.TRUE.equals(patient.getActive())) {
            throw new InvalidCredentialsException();
        }
        Map<String, Object> claims = new HashMap<>();
        claims.put("patient_id", patient.getId().toString());
        claims.put("email", patient.getEmail());
        claims.put("role", "PATIENT");
        String token = jwtTokenProvider.generateToken(claims, patient.getEmail());
        PatientProfile profile = new PatientProfile(
                patient.getId().toString(),
                patient.getFirstName(),
                patient.getEmail(),
                patient.getPhoneNumber(),
                patient.getGender().name(),
                patient.getActive()
        );
        return new PatientLoginResponse(token, 1800, "Bearer", profile);
    }
} 