package com.healthfirst.service;

import com.healthfirst.dto.PatientRegistrationRequest;
import com.healthfirst.dto.PatientRegistrationResponse;
import com.healthfirst.exception.AlreadyExistsException;
import com.healthfirst.exception.InvalidInputException;
import com.healthfirst.model.Patient;
import com.healthfirst.repository.PatientRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.Period;

@Service
public class PatientService {
    private final PatientRepository patientRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public PatientService(PatientRepository patientRepository, BCryptPasswordEncoder passwordEncoder) {
        this.patientRepository = patientRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public PatientRegistrationResponse register(PatientRegistrationRequest req) {
        if (patientRepository.existsByEmail(req.getEmail())) {
            throw new AlreadyExistsException("Email is already registered");
        }
        if (patientRepository.existsByPhoneNumber(req.getPhoneNumber())) {
            throw new AlreadyExistsException("Phone number is already registered");
        }
        if (!req.getPassword().equals(req.getConfirmPassword())) {
            throw new InvalidInputException("Passwords do not match");
        }
        if (!isPasswordStrong(req.getPassword())) {
            throw new InvalidInputException("Password must be at least 8 characters, include uppercase, lowercase, number, and special character");
        }
        if (!isAtLeast13YearsOld(req.getDateOfBirth())) {
            throw new InvalidInputException("Must be at least 13 years old");
        }
        Patient patient = new Patient();
        patient.setFirstName(req.getFirstName());
        patient.setLastName(req.getLastName());
        patient.setEmail(req.getEmail());
        patient.setPhoneNumber(req.getPhoneNumber());
        patient.setPasswordHash(passwordEncoder.encode(req.getPassword()));
        patient.setDateOfBirth(req.getDateOfBirth());
        patient.setGender(Patient.Gender.valueOf(req.getGender().toUpperCase()));
        patient.setAddress(req.getAddress());
        patient.setEmergencyContact(req.getEmergencyContact());
        patient.setMedicalHistory(req.getMedicalHistory());
        patient.setInsuranceInfo(req.getInsuranceInfo());
        patient.setEmailVerified(false);
        patient.setPhoneVerified(false);
        patient.setActive(true);
        patient = patientRepository.save(patient);
        return new PatientRegistrationResponse(
                patient.getId().toString(),
                patient.getEmail(),
                patient.getPhoneNumber(),
                patient.getEmailVerified(),
                patient.getPhoneVerified()
        );
    }

    private boolean isPasswordStrong(String password) {
        return password != null && password.matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$");
    }

    private boolean isAtLeast13YearsOld(LocalDate dob) {
        return dob != null && Period.between(dob, LocalDate.now()).getYears() >= 13;
    }
} 