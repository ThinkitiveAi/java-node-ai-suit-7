package com.healthfirst.service;

import com.healthfirst.dto.PatientLoginRequest;
import com.healthfirst.dto.PatientLoginResponse;
import com.healthfirst.exception.InvalidCredentialsException;
import com.healthfirst.model.Patient;
import com.healthfirst.repository.PatientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PatientLoginServiceTest {
    @Mock
    private PatientRepository patientRepository;
    @Mock
    private JwtTokenProvider jwtTokenProvider;
    private PatientLoginService patientLoginService;
    private BCryptPasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder(12);
        patientLoginService = new PatientLoginService(patientRepository, passwordEncoder, jwtTokenProvider);
    }

    @Test
    void login_success() {
        String email = "test@example.com";
        String password = "SecurePass123!";
        String hashedPassword = passwordEncoder.encode(password);
        UUID patientId = UUID.randomUUID();
        
        Patient patient = new Patient();
        patient.setId(patientId);
        patient.setEmail(email);
        patient.setFirstName("John");
        patient.setPhoneNumber("+1234567890");
        patient.setGender(Patient.Gender.MALE);
        patient.setPasswordHash(hashedPassword);
        patient.setActive(true);
        
        when(patientRepository.findByEmail(email)).thenReturn(Optional.of(patient));
        when(jwtTokenProvider.generateToken(any(), any())).thenReturn("jwt-token");
        
        PatientLoginRequest request = new PatientLoginRequest(email, password);
        PatientLoginResponse response = patientLoginService.login(request);
        
        assertNotNull(response);
        assertEquals("jwt-token", response.getAccessToken());
        assertEquals(1800, response.getExpiresIn());
        assertEquals("Bearer", response.getTokenType());
        assertNotNull(response.getPatient());
        assertEquals(patientId.toString(), response.getPatient().getId());
        assertEquals("John", response.getPatient().getFirstName());
        assertEquals(email, response.getPatient().getEmail());
        assertTrue(response.getPatient().isActive());
    }

    @Test
    void login_invalidEmail() {
        String email = "nonexistent@example.com";
        String password = "SecurePass123!";
        
        when(patientRepository.findByEmail(email)).thenReturn(Optional.empty());
        
        PatientLoginRequest request = new PatientLoginRequest(email, password);
        assertThrows(InvalidCredentialsException.class, () -> patientLoginService.login(request));
    }

    @Test
    void login_invalidPassword() {
        String email = "test@example.com";
        String correctPassword = "SecurePass123!";
        String wrongPassword = "WrongPassword123!";
        String hashedPassword = passwordEncoder.encode(correctPassword);
        
        Patient patient = new Patient();
        patient.setEmail(email);
        patient.setPasswordHash(hashedPassword);
        patient.setActive(true);
        
        when(patientRepository.findByEmail(email)).thenReturn(Optional.of(patient));
        
        PatientLoginRequest request = new PatientLoginRequest(email, wrongPassword);
        assertThrows(InvalidCredentialsException.class, () -> patientLoginService.login(request));
    }

    @Test
    void login_inactiveAccount() {
        String email = "test@example.com";
        String password = "SecurePass123!";
        String hashedPassword = passwordEncoder.encode(password);
        
        Patient patient = new Patient();
        patient.setEmail(email);
        patient.setPasswordHash(hashedPassword);
        patient.setActive(false);
        
        when(patientRepository.findByEmail(email)).thenReturn(Optional.of(patient));
        
        PatientLoginRequest request = new PatientLoginRequest(email, password);
        assertThrows(InvalidCredentialsException.class, () -> patientLoginService.login(request));
    }
} 