package com.healthfirst.dto;

public class ProviderLoginResponse {
    private String accessToken;
    private int expiresIn;
    private String tokenType;
    private ProviderProfile provider;

    public ProviderLoginResponse() {}
    public ProviderLoginResponse(String accessToken, int expiresIn, String tokenType, ProviderProfile provider) {
        this.accessToken = accessToken;
        this.expiresIn = expiresIn;
        this.tokenType = tokenType;
        this.provider = provider;
    }
    public String getAccessToken() { return accessToken; }
    public void setAccessToken(String accessToken) { this.accessToken = accessToken; }
    public int getExpiresIn() { return expiresIn; }
    public void setExpiresIn(int expiresIn) { this.expiresIn = expiresIn; }
    public String getTokenType() { return tokenType; }
    public void setTokenType(String tokenType) { this.tokenType = tokenType; }
    public ProviderProfile getProvider() { return provider; }
    public void setProvider(ProviderProfile provider) { this.provider = provider; }

    public static class ProviderProfile {
        private String id;
        private String email;
        private String firstName;
        private String lastName;
        private String specialization;
        private String verificationStatus;
        public ProviderProfile() {}
        public ProviderProfile(String id, String email, String firstName, String lastName, String specialization, String verificationStatus) {
            this.id = id;
            this.email = email;
            this.firstName = firstName;
            this.lastName = lastName;
            this.specialization = specialization;
            this.verificationStatus = verificationStatus;
        }
        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getFirstName() { return firstName; }
        public void setFirstName(String firstName) { this.firstName = firstName; }
        public String getLastName() { return lastName; }
        public void setLastName(String lastName) { this.lastName = lastName; }
        public String getSpecialization() { return specialization; }
        public void setSpecialization(String specialization) { this.specialization = specialization; }
        public String getVerificationStatus() { return verificationStatus; }
        public void setVerificationStatus(String verificationStatus) { this.verificationStatus = verificationStatus; }
    }
} 