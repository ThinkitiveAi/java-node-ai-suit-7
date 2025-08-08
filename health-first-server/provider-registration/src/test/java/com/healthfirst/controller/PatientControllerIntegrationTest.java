package com.healthfirst.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.healthfirst.dto.PatientLoginRequest;
import com.healthfirst.dto.PatientRegistrationRequest;
import com.healthfirst.model.Address;
import com.healthfirst.model.Patient;
import com.healthfirst.repository.PatientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class PatientControllerIntegrationTest {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private PatientRepository patientRepository;
    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        patientRepository.deleteAll();
    }

    PatientRegistrationRequest buildRegistrationRequest() {
        PatientRegistrationRequest req = new PatientRegistrationRequest();
        req.setFirstName("Jane");
        req.setLastName("Smith");
        req.setEmail("jane.smith@email.com");
        req.setPhoneNumber("+1234567890");
        req.setPassword("SecurePass123!");
        req.setConfirmPassword("SecurePass123!");
        req.setDateOfBirth(LocalDate.of(1990, 5, 15));
        req.setGender("female");
        Address address = new Address();
        address.setStreet("456 Main Street");
        address.setCity("Boston");
        address.setState("MA");
        address.setZip("02101");
        req.setAddress(address);
        return req;
    }

    @Test
    void registerPatient_success() throws Exception {
        mockMvc.perform(post("/api/v1/patient/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(buildRegistrationRequest())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.email").value("jane.smith@email.com"))
                .andExpect(jsonPath("$.data.email_verified").value(false));
    }

    @Test
    void registerPatient_conflict() throws Exception {
        // First registration
        mockMvc.perform(post("/api/v1/patient/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(buildRegistrationRequest())))
                .andExpect(status().isCreated());
        
        // Second registration with same email
        mockMvc.perform(post("/api/v1/patient/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(buildRegistrationRequest())))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void loginPatient_success() throws Exception {
        // Register a patient first
        PatientRegistrationRequest regRequest = buildRegistrationRequest();
        mockMvc.perform(post("/api/v1/patient/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(regRequest)))
                .andExpect(status().isCreated());
        
        // Login with the registered patient
        PatientLoginRequest loginRequest = new PatientLoginRequest();
        loginRequest.setEmail("jane.smith@email.com");
        loginRequest.setPassword("SecurePass123!");
        
        mockMvc.perform(post("/api/v1/patient/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.access_token").exists())
                .andExpect(jsonPath("$.data.expires_in").value(1800))
                .andExpect(jsonPath("$.data.token_type").value("Bearer"))
                .andExpect(jsonPath("$.data.patient.email").value("jane.smith@email.com"));
    }

    @Test
    void loginPatient_invalidCredentials() throws Exception {
        PatientLoginRequest loginRequest = new PatientLoginRequest();
        loginRequest.setEmail("nonexistent@email.com");
        loginRequest.setPassword("WrongPassword123!");
        
        mockMvc.perform(post("/api/v1/patient/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error_code").value("INVALID_CREDENTIALS"));
    }

    @Test
    void loginPatient_inactiveAccount() throws Exception {
        // Register a patient
        PatientRegistrationRequest regRequest = buildRegistrationRequest();
        mockMvc.perform(post("/api/v1/patient/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(regRequest)))
                .andExpect(status().isCreated());
        
        // Deactivate the patient
        Patient patient = patientRepository.findByEmail("jane.smith@email.com").orElseThrow();
        patient.setActive(false);
        patientRepository.save(patient);
        
        // Try to login
        PatientLoginRequest loginRequest = new PatientLoginRequest();
        loginRequest.setEmail("jane.smith@email.com");
        loginRequest.setPassword("SecurePass123!");
        
        mockMvc.perform(post("/api/v1/patient/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false));
    }
} 