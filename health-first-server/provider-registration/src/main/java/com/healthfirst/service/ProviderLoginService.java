package com.healthfirst.service;

import com.healthfirst.dto.ProviderLoginRequest;
import com.healthfirst.dto.ProviderLoginResponse;
import com.healthfirst.dto.ProviderLoginResponse.ProviderProfile;
import com.healthfirst.exception.InvalidCredentialsException;
import com.healthfirst.model.Provider;
import com.healthfirst.repository.ProviderRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
public class ProviderLoginService {
    private final ProviderRepository providerRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    public ProviderLoginService(ProviderRepository providerRepository, BCryptPasswordEncoder passwordEncoder, JwtTokenProvider jwtTokenProvider) {
        this.providerRepository = providerRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    public ProviderLoginResponse login(ProviderLoginRequest request) {
        Optional<Provider> providerOpt = providerRepository.findByEmail(request.getEmail());
        if (providerOpt.isEmpty()) {
            throw new InvalidCredentialsException();
        }
        Provider provider = providerOpt.get();
        if (!passwordEncoder.matches(request.getPassword(), provider.getPasswordHash())) {
            throw new InvalidCredentialsException();
        }
        if (!Boolean.TRUE.equals(provider.getActive()) || provider.getVerificationStatus() != Provider.VerificationStatus.VERIFIED) {
            throw new InvalidCredentialsException();
        }
        Map<String, Object> claims = new HashMap<>();
        claims.put("provider_id", provider.getId().toString());
        claims.put("email", provider.getEmail());
        claims.put("role", "PROVIDER");
        claims.put("specialization", provider.getSpecialization());
        claims.put("verification_status", provider.getVerificationStatus().name());
        String token = jwtTokenProvider.generateToken(claims, provider.getEmail());
        ProviderProfile profile = new ProviderProfile(
                provider.getId().toString(),
                provider.getEmail(),
                provider.getFirstName(),
                provider.getLastName(),
                provider.getSpecialization(),
                provider.getVerificationStatus().name()
        );
        return new ProviderLoginResponse(token, 3600, "Bearer", profile);
    }
} 