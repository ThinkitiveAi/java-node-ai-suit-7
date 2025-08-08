package com.healthfirst.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDate;

public class AvailabilitySearchRequest {
    @JsonProperty("start_date")
    private LocalDate startDate;
    
    @JsonProperty("end_date")
    private LocalDate endDate;
    
    private String location;
    
    @JsonProperty("appointment_type")
    private String appointmentType;
    
    private String specialization;
    
    private String insurance;
    
    @JsonProperty("max_price_cents")
    private Long maxPriceCents;
    
    @JsonProperty("timezone")
    private String timezone;
    
    // Constructors
    public AvailabilitySearchRequest() {}
    
    // Getters and Setters
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    
    public String getAppointmentType() { return appointmentType; }
    public void setAppointmentType(String appointmentType) { this.appointmentType = appointmentType; }
    
    public String getSpecialization() { return specialization; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }
    
    public String getInsurance() { return insurance; }
    public void setInsurance(String insurance) { this.insurance = insurance; }
    
    public Long getMaxPriceCents() { return maxPriceCents; }
    public void setMaxPriceCents(Long maxPriceCents) { this.maxPriceCents = maxPriceCents; }
    
    public String getTimezone() { return timezone; }
    public void setTimezone(String timezone) { this.timezone = timezone; }
} 