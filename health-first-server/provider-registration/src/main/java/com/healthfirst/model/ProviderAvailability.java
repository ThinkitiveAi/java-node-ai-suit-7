package com.healthfirst.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.UUID;

@Entity
@Table(name = "provider_availability")
public class ProviderAvailability {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(name = "provider_id", nullable = false)
    private UUID providerId;
    
    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;
    
    @Column(name = "end_date")
    private LocalDate endDate;
    
    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;
    
    @Column(name = "end_time", nullable = false)
    private LocalTime endTime;
    
    @Column(name = "timezone", nullable = false)
    private String timezone;
    
    @Column(name = "is_recurring", nullable = false)
    private boolean isRecurring;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "recurrence_pattern")
    private RecurrencePattern recurrencePattern;
    
    @ElementCollection
    @CollectionTable(name = "availability_days_of_week", joinColumns = @JoinColumn(name = "availability_id"))
    @Column(name = "day_of_week")
    @Enumerated(EnumType.STRING)
    private java.util.Set<DayOfWeek> daysOfWeek;
    
    @Column(name = "slot_duration_minutes", nullable = false)
    @Min(15)
    @Max(120)
    private int slotDurationMinutes;
    
    @Column(name = "break_duration_minutes")
    @Min(0)
    @Max(60)
    private int breakDurationMinutes;
    
    @Column(name = "price_cents")
    @Min(0)
    private Long priceCents;
    
    @Column(name = "location")
    @Size(max = 500)
    private String location;
    
    @Column(name = "appointment_type")
    @Size(max = 100)
    private String appointmentType;
    
    @Column(name = "notes")
    @Size(max = 1000)
    private String notes;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private AvailabilityStatus status;
    
    @Column(name = "created_at")
    @CreationTimestamp
    private java.time.ZonedDateTime createdAt;
    
    @Column(name = "updated_at")
    @UpdateTimestamp
    private java.time.ZonedDateTime updatedAt;
    
    public enum RecurrencePattern {
        DAILY, WEEKLY, MONTHLY, NONE
    }
    
    public enum AvailabilityStatus {
        ACTIVE, INACTIVE, CANCELLED
    }
    
    // Constructors
    public ProviderAvailability() {}
    
    // Getters and Setters
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    
    public UUID getProviderId() { return providerId; }
    public void setProviderId(UUID providerId) { this.providerId = providerId; }
    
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
    
    public RecurrencePattern getRecurrencePattern() { return recurrencePattern; }
    public void setRecurrencePattern(RecurrencePattern recurrencePattern) { this.recurrencePattern = recurrencePattern; }
    
    public java.util.Set<DayOfWeek> getDaysOfWeek() { return daysOfWeek; }
    public void setDaysOfWeek(java.util.Set<DayOfWeek> daysOfWeek) { this.daysOfWeek = daysOfWeek; }
    
    public int getSlotDurationMinutes() { return slotDurationMinutes; }
    public void setSlotDurationMinutes(int slotDurationMinutes) { this.slotDurationMinutes = slotDurationMinutes; }
    
    public int getBreakDurationMinutes() { return breakDurationMinutes; }
    public void setBreakDurationMinutes(int breakDurationMinutes) { this.breakDurationMinutes = breakDurationMinutes; }
    
    public Long getPriceCents() { return priceCents; }
    public void setPriceCents(Long priceCents) { this.priceCents = priceCents; }
    
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    
    public String getAppointmentType() { return appointmentType; }
    public void setAppointmentType(String appointmentType) { this.appointmentType = appointmentType; }
    
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    
    public AvailabilityStatus getStatus() { return status; }
    public void setStatus(AvailabilityStatus status) { this.status = status; }
    
    public java.time.ZonedDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(java.time.ZonedDateTime createdAt) { this.createdAt = createdAt; }
    
    public java.time.ZonedDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(java.time.ZonedDateTime updatedAt) { this.updatedAt = updatedAt; }
} 