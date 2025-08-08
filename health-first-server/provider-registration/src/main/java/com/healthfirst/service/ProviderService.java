package com.healthfirst.service;

import com.healthfirst.dto.ProviderRegistrationRequest;
import com.healthfirst.dto.ProviderResponseDTO;
import com.healthfirst.exception.AlreadyExistsException;
import com.healthfirst.model.Provider;
import com.healthfirst.repository.ProviderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProviderService {
    private final ProviderRepository providerRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    @Transactional
    public ProviderResponseDTO registerProvider(ProviderRegistrationRequest request) {
        if (providerRepository.existsByEmail(request.getEmail())) {
            throw new AlreadyExistsException("Email already exists");
        }
        if (providerRepository.existsByPhoneNumber(request.getPhoneNumber())) {
            throw new AlreadyExistsException("Phone number already exists");
        }
        if (providerRepository.existsByLicenseNumber(request.getLicenseNumber())) {
            throw new AlreadyExistsException("License number already exists");
        }
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new IllegalArgumentException("Password and confirm password do not match");
        }
        if (!PasswordValidator.isValid(request.getPassword())) {
            throw new IllegalArgumentException("Password must be at least 8 characters, include uppercase, lowercase, number, and special character");
        }
        String hashedPassword = passwordEncoder.encode(request.getPassword());
        Provider provider = Provider.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .phoneNumber(request.getPhoneNumber())
                .passwordHash(hashedPassword)
                .specialization(request.getSpecialization())
                .licenseNumber(request.getLicenseNumber())
                .yearsOfExperience(request.getYearsOfExperience())
                .clinicAddress(request.getClinicAddress())
                .verificationStatus(Provider.VerificationStatus.PENDING)
                .isActive(true)
                .build();
        provider = providerRepository.save(provider);
        return ProviderResponseDTO.builder()
                .providerId(provider.getId().toString())
                .email(provider.getEmail())
                .verificationStatus(provider.getVerificationStatus())
                .build();
    }
} 