package com.healthfirst.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class AvailabilitySearchResponse {
    @JsonProperty("provider_id")
    private String providerId;
    
    @JsonProperty("provider_name")
    private String providerName;
    
    private String specialization;
    
    private String location;
    
    @JsonProperty("appointment_type")
    private String appointmentType;
    
    @JsonProperty("price_cents")
    private Long priceCents;
    
    private List<SlotInfo> slots;
    
    public static class SlotInfo {
        @JsonProperty("slot_id")
        private String slotId;
        
        private LocalDate date;
        
        @JsonProperty("start_time")
        private LocalTime startTime;
        
        @JsonProperty("end_time")
        private LocalTime endTime;
        
        private String timezone;
        
        @JsonProperty("price_cents")
        private Long priceCents;
        
        // Constructors
        public SlotInfo() {}
        
        // Getters and Setters
        public String getSlotId() { return slotId; }
        public void setSlotId(String slotId) { this.slotId = slotId; }
        
        public LocalDate getDate() { return date; }
        public void setDate(LocalDate date) { this.date = date; }
        
        public LocalTime getStartTime() { return startTime; }
        public void setStartTime(LocalTime startTime) { this.startTime = startTime; }
        
        public LocalTime getEndTime() { return endTime; }
        public void setEndTime(LocalTime endTime) { this.endTime = endTime; }
        
        public String getTimezone() { return timezone; }
        public void setTimezone(String timezone) { this.timezone = timezone; }
        
        public Long getPriceCents() { return priceCents; }
        public void setPriceCents(Long priceCents) { this.priceCents = priceCents; }
    }
    
    // Constructors
    public AvailabilitySearchResponse() {}
    
    // Getters and Setters
    public String getProviderId() { return providerId; }
    public void setProviderId(String providerId) { this.providerId = providerId; }
    
    public String getProviderName() { return providerName; }
    public void setProviderName(String providerName) { this.providerName = providerName; }
    
    public String getSpecialization() { return specialization; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }
    
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    
    public String getAppointmentType() { return appointmentType; }
    public void setAppointmentType(String appointmentType) { this.appointmentType = appointmentType; }
    
    public Long getPriceCents() { return priceCents; }
    public void setPriceCents(Long priceCents) { this.priceCents = priceCents; }
    
    public List<SlotInfo> getSlots() { return slots; }
    public void setSlots(List<SlotInfo> slots) { this.slots = slots; }
} 