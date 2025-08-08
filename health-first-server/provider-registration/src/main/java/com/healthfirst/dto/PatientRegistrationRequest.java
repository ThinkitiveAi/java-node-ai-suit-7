package com.healthfirst.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.healthfirst.model.Address;
import com.healthfirst.model.EmergencyContact;
import com.healthfirst.model.InsuranceInfo;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.LocalDate;

public class PatientRegistrationRequest {
    @JsonProperty("first_name")
    @NotBlank
    @Size(min = 2, max = 50)
    private String firstName;

    @JsonProperty("last_name")
    @NotBlank
    @Size(min = 2, max = 50)
    private String lastName;

    @JsonProperty("email")
    @NotBlank
    @Email
    private String email;

    @JsonProperty("phone_number")
    @NotBlank
    @Pattern(regexp = "^\\+?[1-9]\\d{1,14}$", message = "Invalid international phone number format.")
    private String phoneNumber;

    @JsonProperty("password")
    @NotBlank
    @Size(min = 8, max = 100)
    private String password;

    @JsonProperty("confirm_password")
    @NotBlank
    private String confirmPassword;

    @JsonProperty("date_of_birth")
    @NotNull
    private LocalDate dateOfBirth;

    @JsonProperty("gender")
    @NotBlank
    private String gender;

    @JsonProperty("address")
    @Valid
    @NotNull
    private Address address;

    @JsonProperty("emergency_contact")
    @Valid
    private EmergencyContact emergencyContact;

    @JsonProperty("medical_history")
    private java.util.List<String> medicalHistory;

    @JsonProperty("insurance_info")
    @Valid
    private InsuranceInfo insuranceInfo;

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
    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public Address getAddress() { return address; }
    public void setAddress(Address address) { this.address = address; }
    public EmergencyContact getEmergencyContact() { return emergencyContact; }
    public void setEmergencyContact(EmergencyContact emergencyContact) { this.emergencyContact = emergencyContact; }
    public java.util.List<String> getMedicalHistory() { return medicalHistory; }
    public void setMedicalHistory(java.util.List<String> medicalHistory) { this.medicalHistory = medicalHistory; }
    public InsuranceInfo getInsuranceInfo() { return insuranceInfo; }
    public void setInsuranceInfo(InsuranceInfo insuranceInfo) { this.insuranceInfo = insuranceInfo; }
} 