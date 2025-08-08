package com.healthfirst.dto;

import com.healthfirst.model.Provider.VerificationStatus;

public class ProviderResponseDTO {
    private String providerId;
    private String email;
    private VerificationStatus verificationStatus;

    public ProviderResponseDTO() {}
    public ProviderResponseDTO(String providerId, String email, VerificationStatus verificationStatus) {
        this.providerId = providerId;
        this.email = email;
        this.verificationStatus = verificationStatus;
    }
    public String getProviderId() { return providerId; }
    public void setProviderId(String providerId) { this.providerId = providerId; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public VerificationStatus getVerificationStatus() { return verificationStatus; }
    public void setVerificationStatus(VerificationStatus verificationStatus) { this.verificationStatus = verificationStatus; }

    public static Builder builder() {
        return new Builder();
    }
    public static class Builder {
        private String providerId;
        private String email;
        private VerificationStatus verificationStatus;
        public Builder providerId(String providerId) { this.providerId = providerId; return this; }
        public Builder email(String email) { this.email = email; return this; }
        public Builder verificationStatus(VerificationStatus verificationStatus) { this.verificationStatus = verificationStatus; return this; }
        public ProviderResponseDTO build() {
            return new ProviderResponseDTO(providerId, email, verificationStatus);
        }
    }
} 