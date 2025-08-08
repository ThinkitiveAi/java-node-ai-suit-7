package com.healthfirst.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.healthfirst.dto.ProviderRegistrationRequest;
import com.healthfirst.model.ClinicAddress;
import com.healthfirst.repository.ProviderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ProviderControllerIntegrationTest {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private ProviderRepository providerRepository;

    @BeforeEach
    void setUp() {
        providerRepository.deleteAll();
    }

    ProviderRegistrationRequest buildRequest() {
        ClinicAddress address = new ClinicAddress("123 Main St", "Metropolis", "NY", "12345");
        ProviderRegistrationRequest req = new ProviderRegistrationRequest();
        req.setFirstName("John");
        req.setLastName("Doe");
        req.setEmail("john.doe@example.com");
        req.setPhoneNumber("+12345678901");
        req.setPassword("Password1!");
        req.setConfirmPassword("Password1!");
        req.setSpecialization("Cardiology");
        req.setLicenseNumber("LIC12345");
        req.setYearsOfExperience(10);
        req.setClinicAddress(address);
        return req;
    }

    @Test
    void registerProvider_success() throws Exception {
        mockMvc.perform(post("/api/v1/provider/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(buildRequest())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.email").value("john.doe@example.com"))
                .andExpect(jsonPath("$.data.verification_status").value("PENDING"));
    }

    @Test
    void registerProvider_conflict() throws Exception {
        // Save a provider with the same email, phone, and license number
        providerRepository.save(
            com.healthfirst.model.Provider.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .phoneNumber("+12345678901")
                .passwordHash("hash")
                .specialization("Cardiology")
                .licenseNumber("LIC12345")
                .yearsOfExperience(10)
                .clinicAddress(com.healthfirst.model.ClinicAddress.builder()
                        .street("123 Main St")
                        .city("Metropolis")
                        .state("NY")
                        .zip("12345")
                        .build())
                .isActive(true)
                .verificationStatus(com.healthfirst.model.Provider.VerificationStatus.PENDING)
                .build()
        );
        mockMvc.perform(post("/api/v1/provider/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(buildRequest())))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").exists());
    }
} 