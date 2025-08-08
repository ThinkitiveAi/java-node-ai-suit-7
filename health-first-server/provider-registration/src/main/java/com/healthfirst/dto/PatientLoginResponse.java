package com.healthfirst.dto;

public class PatientLoginResponse {
    private String accessToken;
    private int expiresIn;
    private String tokenType;
    private PatientProfile patient;

    public PatientLoginResponse() {}
    public PatientLoginResponse(String accessToken, int expiresIn, String tokenType, PatientProfile patient) {
        this.accessToken = accessToken;
        this.expiresIn = expiresIn;
        this.tokenType = tokenType;
        this.patient = patient;
    }
    public String getAccessToken() { return accessToken; }
    public void setAccessToken(String accessToken) { this.accessToken = accessToken; }
    public int getExpiresIn() { return expiresIn; }
    public void setExpiresIn(int expiresIn) { this.expiresIn = expiresIn; }
    public String getTokenType() { return tokenType; }
    public void setTokenType(String tokenType) { this.tokenType = tokenType; }
    public PatientProfile getPatient() { return patient; }
    public void setPatient(PatientProfile patient) { this.patient = patient; }

    public static class PatientProfile {
        private String id;
        private String firstName;
        private String email;
        private String phoneNumber;
        private String gender;
        private boolean isActive;
        public PatientProfile() {}
        public PatientProfile(String id, String firstName, String email, String phoneNumber, String gender, boolean isActive) {
            this.id = id;
            this.firstName = firstName;
            this.email = email;
            this.phoneNumber = phoneNumber;
            this.gender = gender;
            this.isActive = isActive;
        }
        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        public String getFirstName() { return firstName; }
        public void setFirstName(String firstName) { this.firstName = firstName; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPhoneNumber() { return phoneNumber; }
        public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
        public String getGender() { return gender; }
        public void setGender(String gender) { this.gender = gender; }
        public boolean isActive() { return isActive; }
        public void setActive(boolean active) { isActive = active; }
    }
} 