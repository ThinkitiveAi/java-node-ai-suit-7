package com.healthfirst.service;

import com.healthfirst.model.AppointmentSlot;
import com.healthfirst.model.ProviderAvailability;
import org.springframework.stereotype.Component;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Component
public class AvailabilitySlotGenerator {
    
    public List<AppointmentSlot> generateSlots(ProviderAvailability availability) {
        List<AppointmentSlot> slots = new ArrayList<>();
        
        if (availability.isRecurring()) {
            slots.addAll(generateRecurringSlots(availability));
        } else {
            slots.addAll(generateSingleDaySlots(availability, availability.getStartDate()));
        }
        
        return slots;
    }
    
    private List<AppointmentSlot> generateRecurringSlots(ProviderAvailability availability) {
        List<AppointmentSlot> slots = new ArrayList<>();
        LocalDate currentDate = availability.getStartDate();
        LocalDate endDate = availability.getEndDate() != null ? availability.getEndDate() : 
                           currentDate.plusMonths(3); // Default 3 months if no end date
        
        while (!currentDate.isAfter(endDate)) {
            if (shouldGenerateSlotsForDate(availability, currentDate)) {
                slots.addAll(generateSingleDaySlots(availability, currentDate));
            }
            currentDate = getNextDate(availability, currentDate);
        }
        
        return slots;
    }
    
    private boolean shouldGenerateSlotsForDate(ProviderAvailability availability, LocalDate date) {
        if (availability.getDaysOfWeek() == null || availability.getDaysOfWeek().isEmpty()) {
            return true; // Generate for all days if no specific days specified
        }
        return availability.getDaysOfWeek().contains(date.getDayOfWeek());
    }
    
    private LocalDate getNextDate(ProviderAvailability availability, LocalDate currentDate) {
        switch (availability.getRecurrencePattern()) {
            case DAILY:
                return currentDate.plusDays(1);
            case WEEKLY:
                return currentDate.plusWeeks(1);
            case MONTHLY:
                return currentDate.plusMonths(1);
            default:
                return currentDate.plusDays(1);
        }
    }
    
    private List<AppointmentSlot> generateSingleDaySlots(ProviderAvailability availability, LocalDate date) {
        List<AppointmentSlot> slots = new ArrayList<>();
        
        LocalTime currentTime = availability.getStartTime();
        LocalTime endTime = availability.getEndTime();
        int slotDuration = availability.getSlotDurationMinutes();
        int breakDuration = availability.getBreakDurationMinutes();
        
        while (currentTime.plusMinutes(slotDuration).isBefore(endTime) || 
               currentTime.plusMinutes(slotDuration).equals(endTime)) {
            
            LocalTime slotEndTime = currentTime.plusMinutes(slotDuration);
            
            AppointmentSlot slot = new AppointmentSlot();
            slot.setProviderId(availability.getProviderId());
            slot.setAvailabilityId(availability.getId());
            slot.setDate(date);
            slot.setStartTime(currentTime);
            slot.setEndTime(slotEndTime);
            slot.setTimezone(availability.getTimezone());
            slot.setPriceCents(availability.getPriceCents());
            slot.setLocation(availability.getLocation());
            slot.setAppointmentType(availability.getAppointmentType());
            slot.setNotes(availability.getNotes());
            slot.setStatus(AppointmentSlot.SlotStatus.AVAILABLE);
            
            slots.add(slot);
            
            // Add break time
            currentTime = slotEndTime.plusMinutes(breakDuration);
        }
        
        return slots;
    }
    
    public boolean hasTimeConflict(LocalTime start1, LocalTime end1, LocalTime start2, LocalTime end2) {
        return start1.isBefore(end2) && start2.isBefore(end1);
    }
} 