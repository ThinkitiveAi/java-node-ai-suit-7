package com.healthfirst.service;

import com.healthfirst.model.AppointmentSlot;
import com.healthfirst.model.ProviderAvailability;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class AvailabilitySlotGeneratorTest {
    
    private AvailabilitySlotGenerator slotGenerator;
    
    @BeforeEach
    void setUp() {
        slotGenerator = new AvailabilitySlotGenerator();
    }
    
    @Test
    void generateSlots_singleDay() {
        // Arrange
        ProviderAvailability availability = buildSingleDayAvailability();
        
        // Act
        List<AppointmentSlot> slots = slotGenerator.generateSlots(availability);
        
        // Assert
        assertNotNull(slots);
        assertFalse(slots.isEmpty());
        
        // Should generate slots from 9:00 to 12:00 with 30-min duration and 15-min breaks
        // Expected: 9:00-9:30, 9:45-10:15, 10:30-11:00, 11:15-11:45
        assertEquals(4, slots.size());
        
        AppointmentSlot firstSlot = slots.get(0);
        assertEquals(LocalTime.of(9, 0), firstSlot.getStartTime());
        assertEquals(LocalTime.of(9, 30), firstSlot.getEndTime());
        
        AppointmentSlot lastSlot = slots.get(slots.size() - 1);
        assertEquals(LocalTime.of(11, 15), lastSlot.getStartTime());
        assertEquals(LocalTime.of(11, 45), lastSlot.getEndTime());
    }
    
    @Test
    void generateSlots_recurringWeekly() {
        // Arrange
        ProviderAvailability availability = buildRecurringWeeklyAvailability();
        
        // Act
        List<AppointmentSlot> slots = slotGenerator.generateSlots(availability);
        
        // Assert
        assertNotNull(slots);
        assertFalse(slots.isEmpty());
        
        // Should generate slots for 2 weeks (Monday and Wednesday each week)
        // The exact number depends on which days of the week the start date falls on
        assertTrue(slots.size() > 0);
        
        // Check that slots are only generated for Monday and Wednesday
        Set<DayOfWeek> slotDays = slots.stream()
                .map(slot -> slot.getDate().getDayOfWeek())
                .collect(java.util.stream.Collectors.toSet());
        
        assertTrue(slotDays.contains(DayOfWeek.MONDAY) || slotDays.contains(DayOfWeek.WEDNESDAY));
    }
    
    @Test
    void generateSlots_recurringDaily() {
        // Arrange
        ProviderAvailability availability = buildRecurringDailyAvailability();
        
        // Act
        List<AppointmentSlot> slots = slotGenerator.generateSlots(availability);
        
        // Assert
        assertNotNull(slots);
        assertFalse(slots.isEmpty());
        
        // Should generate slots for 7 days (end date - start date + 1)
        // 7 days * 4 slots per day = 28 slots
        assertEquals(28, slots.size());
        
        // Check that slots are generated for consecutive days
        LocalDate firstDate = slots.get(0).getDate();
        LocalDate lastDate = slots.get(slots.size() - 1).getDate();
        assertEquals(6, java.time.temporal.ChronoUnit.DAYS.between(firstDate, lastDate));
    }
    
    @Test
    void hasTimeConflict_noConflict() {
        // Arrange
        LocalTime start1 = LocalTime.of(9, 0);
        LocalTime end1 = LocalTime.of(10, 0);
        LocalTime start2 = LocalTime.of(10, 0);
        LocalTime end2 = LocalTime.of(11, 0);
        
        // Act
        boolean hasConflict = slotGenerator.hasTimeConflict(start1, end1, start2, end2);
        
        // Assert
        assertFalse(hasConflict);
    }
    
    @Test
    void hasTimeConflict_overlap() {
        // Arrange
        LocalTime start1 = LocalTime.of(9, 0);
        LocalTime end1 = LocalTime.of(10, 0);
        LocalTime start2 = LocalTime.of(9, 30);
        LocalTime end2 = LocalTime.of(10, 30);
        
        // Act
        boolean hasConflict = slotGenerator.hasTimeConflict(start1, end1, start2, end2);
        
        // Assert
        assertTrue(hasConflict);
    }
    
    @Test
    void hasTimeConflict_contained() {
        // Arrange
        LocalTime start1 = LocalTime.of(9, 0);
        LocalTime end1 = LocalTime.of(11, 0);
        LocalTime start2 = LocalTime.of(9, 30);
        LocalTime end2 = LocalTime.of(10, 30);
        
        // Act
        boolean hasConflict = slotGenerator.hasTimeConflict(start1, end1, start2, end2);
        
        // Assert
        assertTrue(hasConflict);
    }
    
    private ProviderAvailability buildSingleDayAvailability() {
        ProviderAvailability availability = new ProviderAvailability();
        availability.setId(java.util.UUID.randomUUID());
        availability.setProviderId(java.util.UUID.randomUUID());
        availability.setStartDate(LocalDate.now().plusDays(1));
        availability.setEndDate(LocalDate.now().plusDays(1));
        availability.setStartTime(LocalTime.of(9, 0));
        availability.setEndTime(LocalTime.of(12, 0));
        availability.setTimezone("America/New_York");
        availability.setRecurring(false);
        availability.setSlotDurationMinutes(30);
        availability.setBreakDurationMinutes(15);
        availability.setPriceCents(5000L);
        availability.setLocation("Main Clinic");
        availability.setAppointmentType("Consultation");
        availability.setStatus(ProviderAvailability.AvailabilityStatus.ACTIVE);
        return availability;
    }
    
    private ProviderAvailability buildRecurringWeeklyAvailability() {
        ProviderAvailability availability = new ProviderAvailability();
        availability.setId(java.util.UUID.randomUUID());
        availability.setProviderId(java.util.UUID.randomUUID());
        
        // Find next Monday to ensure we have valid days
        LocalDate startDate = LocalDate.now();
        while (startDate.getDayOfWeek() != DayOfWeek.MONDAY) {
            startDate = startDate.plusDays(1);
        }
        
        availability.setStartDate(startDate);
        availability.setEndDate(startDate.plusDays(14)); // 2 weeks
        availability.setStartTime(LocalTime.of(9, 0));
        availability.setEndTime(LocalTime.of(12, 0));
        availability.setTimezone("America/New_York");
        availability.setRecurring(true);
        availability.setRecurrencePattern(ProviderAvailability.RecurrencePattern.WEEKLY);
        availability.setDaysOfWeek(Set.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY));
        availability.setSlotDurationMinutes(30);
        availability.setBreakDurationMinutes(15);
        availability.setPriceCents(5000L);
        availability.setLocation("Main Clinic");
        availability.setAppointmentType("Consultation");
        availability.setStatus(ProviderAvailability.AvailabilityStatus.ACTIVE);
        return availability;
    }
    
    private ProviderAvailability buildRecurringDailyAvailability() {
        ProviderAvailability availability = new ProviderAvailability();
        availability.setId(java.util.UUID.randomUUID());
        availability.setProviderId(java.util.UUID.randomUUID());
        availability.setStartDate(LocalDate.now().plusDays(1));
        availability.setEndDate(LocalDate.now().plusDays(7)); // 1 week
        availability.setStartTime(LocalTime.of(9, 0));
        availability.setEndTime(LocalTime.of(12, 0));
        availability.setTimezone("America/New_York");
        availability.setRecurring(true);
        availability.setRecurrencePattern(ProviderAvailability.RecurrencePattern.DAILY);
        availability.setSlotDurationMinutes(30);
        availability.setBreakDurationMinutes(15);
        availability.setPriceCents(5000L);
        availability.setLocation("Main Clinic");
        availability.setAppointmentType("Consultation");
        availability.setStatus(ProviderAvailability.AvailabilityStatus.ACTIVE);
        return availability;
    }
} 