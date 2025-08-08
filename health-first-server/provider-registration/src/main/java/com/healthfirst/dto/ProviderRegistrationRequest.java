package com.healthfirst.dto;

import com.healthfirst.model.ClinicAddress;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

public class ProviderRegistrationRequest {
    @NotBlank
    @Size(min = 2, max = 50)
    private String firstName;
    @NotBlank
    @Size(min = 2, max = 50)
    private String lastName;
    @NotBlank
    @Email
    private String email;
    @NotBlank
    @Pattern(regexp = "^\\+?[1-9]\\d{1,14}$", message = "Invalid international phone number format.")
    private String phoneNumber;
    @NotBlank
    @Size(min = 8, max = 100)
    private String password;
    @NotBlank
    private String confirmPassword;
    @NotBlank
    @Size(min = 3, max = 100)
    private String specialization;
    @NotBlank
    @Pattern(regexp = "^[a-zA-Z0-9]+$", message = "License number must be alphanumeric.")
    private String licenseNumber;
    @NotNull
    @Min(0)
    @Max(50)
    private Integer yearsOfExperience;
    @Valid
    @NotNull
    private ClinicAddress clinicAddress;

    public ProviderRegistrationRequest() {}
    public ProviderRegistrationRequest(String firstName, String lastName, String email, String phoneNumber, String password, String confirmPassword, String specialization, String licenseNumber, Integer yearsOfExperience, ClinicAddress clinicAddress) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.password = password;
        this.confirmPassword = confirmPassword;
        this.specialization = specialization;
        this.licenseNumber = licenseNumber;
        this.yearsOfExperience = yearsOfExperience;
        this.clinicAddress = clinicAddress;
    }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getConfirmPassword() { return confirmPassword; }
    public void setConfirmPassword(String confirmPassword) { this.confirmPassword = confirmPassword; }
    public String getSpecialization() { return specialization; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }
    public String getLicenseNumber() { return licenseNumber; }
    public void setLicenseNumber(String licenseNumber) { this.licenseNumber = licenseNumber; }
    public Integer getYearsOfExperience() { return yearsOfExperience; }
    public void setYearsOfExperience(Integer yearsOfExperience) { this.yearsOfExperience = yearsOfExperience; }
    public ClinicAddress getClinicAddress() { return clinicAddress; }
    public void setClinicAddress(ClinicAddress clinicAddress) { this.clinicAddress = clinicAddress; }
} 