package com.healthfirst.dto;

import jakarta.validation.constraints.*;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Set;

public class CreateAvailabilityRequest {
    @NotNull
    @JsonProperty("provider_id")
    private String providerId;
    
    @NotNull
    @JsonProperty("start_date")
    private LocalDate startDate;
    
    @JsonProperty("end_date")
    private LocalDate endDate;
    
    @NotNull
    @JsonProperty("start_time")
    private LocalTime startTime;
    
    @NotNull
    @JsonProperty("end_time")
    private LocalTime endTime;
    
    @NotBlank
    private String timezone;
    
    @JsonProperty("is_recurring")
    private boolean isRecurring;
    
    @JsonProperty("recurrence_pattern")
    private String recurrencePattern;
    
    @JsonProperty("days_of_week")
    private Set<DayOfWeek> daysOfWeek;
    
    @NotNull
    @Min(15)
    @Max(120)
    @JsonProperty("slot_duration_minutes")
    private Integer slotDurationMinutes;
    
    @Min(0)
    @Max(60)
    @JsonProperty("break_duration_minutes")
    private Integer breakDurationMinutes = 0;
    
    @Min(0)
    @JsonProperty("price_cents")
    private Long priceCents;
    
    @Size(max = 500)
    private String location;
    
    @Size(max = 100)
    @JsonProperty("appointment_type")
    private String appointmentType;
    
    @Size(max = 1000)
    private String notes;
    
    // Constructors
    public CreateAvailabilityRequest() {}
    
    // Getters and Setters
    public String getProviderId() { return providerId; }
    public void setProviderId(String providerId) { this.providerId = providerId; }
    
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    
    public LocalTime getStartTime() { return startTime; }
    public void setStartTime(LocalTime startTime) { this.startTime = startTime; }
    
    public LocalTime getEndTime() { return endTime; }
    public void setEndTime(LocalTime endTime) { this.endTime = endTime; }
    
    public String getTimezone() { return timezone; }
    public void setTimezone(String timezone) { this.timezone = timezone; }
    
    public boolean isRecurring() { return isRecurring; }
    public void setRecurring(boolean recurring) { isRecurring = recurring; }
    
    public String getRecurrencePattern() { return recurrencePattern; }
    public void setRecurrencePattern(String recurrencePattern) { this.recurrencePattern = recurrencePattern; }
    
    public Set<DayOfWeek> getDaysOfWeek() { return daysOfWeek; }
    public void setDaysOfWeek(Set<DayOfWeek> daysOfWeek) { this.daysOfWeek = daysOfWeek; }
    
    public Integer getSlotDurationMinutes() { return slotDurationMinutes; }
    public void setSlotDurationMinutes(Integer slotDurationMinutes) { this.slotDurationMinutes = slotDurationMinutes; }
    
    public Integer getBreakDurationMinutes() { return breakDurationMinutes; }
    public void setBreakDurationMinutes(Integer breakDurationMinutes) { this.breakDurationMinutes = breakDurationMinutes; }
    
    public Long getPriceCents() { return priceCents; }
    public void setPriceCents(Long priceCents) { this.priceCents = priceCents; }
    
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    
    public String getAppointmentType() { return appointmentType; }
    public void setAppointmentType(String appointmentType) { this.appointmentType = appointmentType; }
    
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
} 