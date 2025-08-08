package com.healthfirst.service;

import com.healthfirst.dto.CreateAvailabilityRequest;
import com.healthfirst.exception.InvalidInputException;
import com.healthfirst.model.AppointmentSlot;
import com.healthfirst.model.Provider;
import com.healthfirst.model.ProviderAvailability;
import com.healthfirst.repository.AppointmentSlotRepository;
import com.healthfirst.repository.ProviderAvailabilityRepository;
import com.healthfirst.repository.ProviderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AvailabilityServiceTest {
    
    @Mock
    private ProviderAvailabilityRepository availabilityRepository;
    @Mock
    private AppointmentSlotRepository slotRepository;
    @Mock
    private ProviderRepository providerRepository;
    @Mock
    private AvailabilitySlotGenerator slotGenerator;
    
    private AvailabilityService availabilityService;
    
    @BeforeEach
    void setUp() {
        availabilityService = new AvailabilityService(availabilityRepository, slotRepository, 
                                                     providerRepository, slotGenerator);
    }
    
    @Test
    void createAvailability_success() {
        // Arrange
        UUID providerId = UUID.randomUUID();
        CreateAvailabilityRequest request = buildValidRequest(providerId.toString());
        
        Provider provider = new Provider();
        provider.setId(providerId);
        provider.setSpecialization("Cardiology");
        
        ProviderAvailability savedAvailability = new ProviderAvailability();
        savedAvailability.setId(UUID.randomUUID());
        savedAvailability.setProviderId(providerId);
        
        List<AppointmentSlot> generatedSlots = Arrays.asList(new AppointmentSlot(), new AppointmentSlot());
        
        when(providerRepository.findById(providerId)).thenReturn(Optional.of(provider));
        when(availabilityRepository.findByProviderIdAndDateRangeAndStatus(any(), any(), any(), any()))
                .thenReturn(Collections.emptyList());
        when(availabilityRepository.save(any())).thenReturn(savedAvailability);
        when(slotGenerator.generateSlots(any())).thenReturn(generatedSlots);
        when(slotRepository.saveAll(any())).thenReturn(generatedSlots);
        
        // Act
        ProviderAvailability result = availabilityService.createAvailability(request);
        
        // Assert
        assertNotNull(result);
        assertEquals(providerId, result.getProviderId());
        verify(availabilityRepository).save(any());
        verify(slotRepository).saveAll(generatedSlots);
    }
    
    @Test
    void createAvailability_providerNotFound() {
        // Arrange
        UUID providerId = UUID.randomUUID();
        CreateAvailabilityRequest request = buildValidRequest(providerId.toString());
        
        when(providerRepository.findById(providerId)).thenReturn(Optional.empty());
        
        // Act & Assert
        assertThrows(InvalidInputException.class, () -> availabilityService.createAvailability(request));
        verify(availabilityRepository, never()).save(any());
    }
    
    @Test
    void createAvailability_invalidTimeConstraints() {
        // Arrange
        UUID providerId = UUID.randomUUID();
        CreateAvailabilityRequest request = buildValidRequest(providerId.toString());
        request.setStartTime(LocalTime.of(14, 0));
        request.setEndTime(LocalTime.of(10, 0)); // End before start
        
        // Act & Assert
        assertThrows(InvalidInputException.class, () -> availabilityService.createAvailability(request));
    }
    
    @Test
    void createAvailability_pastStartDate() {
        // Arrange
        UUID providerId = UUID.randomUUID();
        CreateAvailabilityRequest request = buildValidRequest(providerId.toString());
        request.setStartDate(LocalDate.now().minusDays(1)); // Past date
        
        // Act & Assert
        assertThrows(InvalidInputException.class, () -> availabilityService.createAvailability(request));
    }
    
    @Test
    void createAvailability_conflictWithExisting() {
        // Arrange
        UUID providerId = UUID.randomUUID();
        CreateAvailabilityRequest request = buildValidRequest(providerId.toString());
        
        Provider provider = new Provider();
        provider.setId(providerId);
        
        ProviderAvailability existingAvailability = new ProviderAvailability();
        existingAvailability.setStartDate(LocalDate.now().plusDays(1));
        existingAvailability.setEndDate(LocalDate.now().plusDays(7));
        existingAvailability.setStartTime(LocalTime.of(9, 0));
        existingAvailability.setEndTime(LocalTime.of(17, 0));
        
        when(providerRepository.findById(providerId)).thenReturn(Optional.of(provider));
        when(availabilityRepository.findByProviderIdAndDateRangeAndStatus(any(), any(), any(), any()))
                .thenReturn(Arrays.asList(existingAvailability));
        
        // Act & Assert
        assertThrows(InvalidInputException.class, () -> availabilityService.createAvailability(request));
    }
    
    @Test
    void updateSlot_success() {
        // Arrange
        UUID slotId = UUID.randomUUID();
        UUID providerId = UUID.randomUUID();
        LocalTime newStartTime = LocalTime.of(10, 0);
        LocalTime newEndTime = LocalTime.of(10, 30);
        Long newPrice = 5000L;
        String newNotes = "Updated notes";
        
        AppointmentSlot existingSlot = new AppointmentSlot();
        existingSlot.setId(slotId);
        existingSlot.setProviderId(providerId);
        existingSlot.setStatus(AppointmentSlot.SlotStatus.AVAILABLE);
        
        when(slotRepository.findById(slotId)).thenReturn(Optional.of(existingSlot));
        when(slotRepository.findConflictingSlots(any(), any(), any(), any()))
                .thenReturn(Collections.emptyList());
        when(slotRepository.save(any())).thenReturn(existingSlot);
        
        // Act
        AppointmentSlot result = availabilityService.updateSlot(slotId, newStartTime, newEndTime, newPrice, newNotes);
        
        // Assert
        assertNotNull(result);
        verify(slotRepository).save(existingSlot);
    }
    
    @Test
    void updateSlot_slotNotFound() {
        // Arrange
        UUID slotId = UUID.randomUUID();
        
        when(slotRepository.findById(slotId)).thenReturn(Optional.empty());
        
        // Act & Assert
        assertThrows(InvalidInputException.class, () -> 
                availabilityService.updateSlot(slotId, LocalTime.of(10, 0), LocalTime.of(10, 30), null, null));
    }
    
    @Test
    void updateSlot_bookedSlot() {
        // Arrange
        UUID slotId = UUID.randomUUID();
        
        AppointmentSlot bookedSlot = new AppointmentSlot();
        bookedSlot.setId(slotId);
        bookedSlot.setStatus(AppointmentSlot.SlotStatus.BOOKED);
        
        when(slotRepository.findById(slotId)).thenReturn(Optional.of(bookedSlot));
        
        // Act & Assert
        assertThrows(InvalidInputException.class, () -> 
                availabilityService.updateSlot(slotId, LocalTime.of(10, 0), LocalTime.of(10, 30), null, null));
    }
    
    private CreateAvailabilityRequest buildValidRequest(String providerId) {
        CreateAvailabilityRequest request = new CreateAvailabilityRequest();
        request.setProviderId(providerId);
        request.setStartDate(LocalDate.now().plusDays(1));
        request.setEndDate(LocalDate.now().plusDays(7));
        request.setStartTime(LocalTime.of(9, 0));
        request.setEndTime(LocalTime.of(17, 0));
        request.setTimezone("America/New_York");
        request.setRecurring(false);
        request.setSlotDurationMinutes(30);
        request.setBreakDurationMinutes(15);
        request.setPriceCents(5000L);
        request.setLocation("Main Clinic");
        request.setAppointmentType("Consultation");
        request.setDaysOfWeek(Set.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY));
        return request;
    }
} 