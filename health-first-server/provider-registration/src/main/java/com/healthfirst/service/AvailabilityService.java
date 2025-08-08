package com.healthfirst.service;

import com.healthfirst.dto.AvailabilitySearchRequest;
import com.healthfirst.dto.AvailabilitySearchResponse;
import com.healthfirst.dto.CreateAvailabilityRequest;
import com.healthfirst.exception.InvalidInputException;
import com.healthfirst.model.AppointmentSlot;
import com.healthfirst.model.Provider;
import com.healthfirst.model.ProviderAvailability;
import com.healthfirst.repository.AppointmentSlotRepository;
import com.healthfirst.repository.ProviderAvailabilityRepository;
import com.healthfirst.repository.ProviderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AvailabilityService {
    
    private final ProviderAvailabilityRepository availabilityRepository;
    private final AppointmentSlotRepository slotRepository;
    private final ProviderRepository providerRepository;
    private final AvailabilitySlotGenerator slotGenerator;
    
    public AvailabilityService(ProviderAvailabilityRepository availabilityRepository,
                              AppointmentSlotRepository slotRepository,
                              ProviderRepository providerRepository,
                              AvailabilitySlotGenerator slotGenerator) {
        this.availabilityRepository = availabilityRepository;
        this.slotRepository = slotRepository;
        this.providerRepository = providerRepository;
        this.slotGenerator = slotGenerator;
    }
    
    @Transactional
    public ProviderAvailability createAvailability(CreateAvailabilityRequest request) {
        // Validate provider exists
        UUID providerId = UUID.fromString(request.getProviderId());
        Provider provider = providerRepository.findById(providerId)
                .orElseThrow(() -> new InvalidInputException("Provider not found"));
        
        // Validate time constraints
        validateTimeConstraints(request);
        
        // Check for conflicts
        checkForConflicts(providerId, request);
        
        // Create availability
        ProviderAvailability availability = new ProviderAvailability();
        availability.setProviderId(providerId);
        availability.setStartDate(request.getStartDate());
        availability.setEndDate(request.getEndDate());
        availability.setStartTime(request.getStartTime());
        availability.setEndTime(request.getEndTime());
        availability.setTimezone(request.getTimezone());
        availability.setRecurring(request.isRecurring());
        availability.setRecurrencePattern(parseRecurrencePattern(request.getRecurrencePattern()));
        availability.setDaysOfWeek(request.getDaysOfWeek());
        availability.setSlotDurationMinutes(request.getSlotDurationMinutes());
        availability.setBreakDurationMinutes(request.getBreakDurationMinutes());
        availability.setPriceCents(request.getPriceCents());
        availability.setLocation(request.getLocation());
        availability.setAppointmentType(request.getAppointmentType());
        availability.setNotes(request.getNotes());
        availability.setStatus(ProviderAvailability.AvailabilityStatus.ACTIVE);
        
        availability = availabilityRepository.save(availability);
        
        // Generate slots
        List<AppointmentSlot> slots = slotGenerator.generateSlots(availability);
        slotRepository.saveAll(slots);
        
        return availability;
    }
    
    @Transactional
    public AppointmentSlot updateSlot(UUID slotId, LocalTime startTime, LocalTime endTime, 
                                     Long priceCents, String notes) {
        AppointmentSlot slot = slotRepository.findById(slotId)
                .orElseThrow(() -> new InvalidInputException("Slot not found"));
        
        if (slot.getStatus() != AppointmentSlot.SlotStatus.AVAILABLE) {
            throw new InvalidInputException("Cannot update booked or completed slot");
        }
        
        // Check for conflicts
        List<AppointmentSlot> conflicts = slotRepository.findConflictingSlots(
                slot.getProviderId(), slot.getDate(), startTime, endTime);
        conflicts.removeIf(s -> s.getId().equals(slotId));
        
        if (!conflicts.isEmpty()) {
            throw new InvalidInputException("Time slot conflicts with existing availability");
        }
        
        slot.setStartTime(startTime);
        slot.setEndTime(endTime);
        slot.setPriceCents(priceCents);
        slot.setNotes(notes);
        
        return slotRepository.save(slot);
    }
    
    @Transactional
    public void deleteAvailability(UUID availabilityId, boolean deleteRecurring) {
        ProviderAvailability availability = availabilityRepository.findById(availabilityId)
                .orElseThrow(() -> new InvalidInputException("Availability not found"));
        
        if (deleteRecurring) {
            // Check if any slots are booked
            if (slotRepository.hasBookedSlots(availabilityId)) {
                throw new InvalidInputException("Cannot delete availability with booked appointments");
            }
            
            // Delete all related slots
            List<AppointmentSlot> slots = slotRepository.findByProviderIdAndStatus(
                    availability.getProviderId(), AppointmentSlot.SlotStatus.AVAILABLE);
            slots.removeIf(slot -> !slot.getAvailabilityId().equals(availabilityId));
            slotRepository.deleteAll(slots);
            
            availabilityRepository.delete(availability);
        } else {
            // Only delete future slots
            LocalDate today = LocalDate.now();
            List<AppointmentSlot> futureSlots = slotRepository.findAvailableSlotsByDateRange(
                    availability.getProviderId(), today, LocalDate.MAX);
            futureSlots.removeIf(slot -> !slot.getAvailabilityId().equals(availabilityId));
            slotRepository.deleteAll(futureSlots);
        }
    }
    
    public List<AppointmentSlot> getProviderAvailability(UUID providerId, LocalDate startDate, 
                                                        LocalDate endDate) {
        return slotRepository.findAvailableSlotsByDateRange(providerId, startDate, endDate);
    }
    
    public List<AvailabilitySearchResponse> searchAvailability(AvailabilitySearchRequest request) {
        List<AppointmentSlot> availableSlots = slotRepository.searchAvailableSlots(
                request.getStartDate(), request.getEndDate(), request.getLocation(),
                request.getAppointmentType(), request.getMaxPriceCents());
        
        // Group by provider
        Map<UUID, List<AppointmentSlot>> slotsByProvider = availableSlots.stream()
                .collect(Collectors.groupingBy(AppointmentSlot::getProviderId));
        
        List<AvailabilitySearchResponse> responses = new ArrayList<>();
        
        for (Map.Entry<UUID, List<AppointmentSlot>> entry : slotsByProvider.entrySet()) {
            UUID providerId = entry.getKey();
            List<AppointmentSlot> slots = entry.getValue();
            
            Provider provider = providerRepository.findById(providerId).orElse(null);
            if (provider == null) continue;
            
            // Filter by specialization if specified
            if (request.getSpecialization() != null && 
                !request.getSpecialization().equals(provider.getSpecialization())) {
                continue;
            }
            
            AvailabilitySearchResponse response = new AvailabilitySearchResponse();
            response.setProviderId(providerId.toString());
            response.setProviderName(provider.getFirstName() + " " + provider.getLastName());
            response.setSpecialization(provider.getSpecialization());
            response.setLocation(slots.get(0).getLocation());
            response.setAppointmentType(slots.get(0).getAppointmentType());
            response.setPriceCents(slots.get(0).getPriceCents());
            
            List<AvailabilitySearchResponse.SlotInfo> slotInfos = slots.stream()
                    .map(this::convertToSlotInfo)
                    .collect(Collectors.toList());
            response.setSlots(slotInfos);
            
            responses.add(response);
        }
        
        return responses;
    }
    
    private void validateTimeConstraints(CreateAvailabilityRequest request) {
        if (request.getStartTime().isAfter(request.getEndTime())) {
            throw new InvalidInputException("Start time must be before end time");
        }
        
        if (request.getStartDate().isBefore(LocalDate.now())) {
            throw new InvalidInputException("Start date cannot be in the past");
        }
        
        if (request.getEndDate() != null && request.getStartDate().isAfter(request.getEndDate())) {
            throw new InvalidInputException("Start date must be before end date");
        }
        
        // Validate timezone
        try {
            ZoneId.of(request.getTimezone());
        } catch (Exception e) {
            throw new InvalidInputException("Invalid timezone: " + request.getTimezone());
        }
    }
    
    private void checkForConflicts(UUID providerId, CreateAvailabilityRequest request) {
        LocalDate endDate = request.getEndDate() != null ? request.getEndDate() : 
                           request.getStartDate().plusMonths(3);
        
        List<ProviderAvailability> existingAvailabilities = availabilityRepository
                .findByProviderIdAndDateRangeAndStatus(providerId, request.getStartDate(), 
                                                      endDate, ProviderAvailability.AvailabilityStatus.ACTIVE);
        
        for (ProviderAvailability existing : existingAvailabilities) {
            if (hasOverlap(request, existing)) {
                throw new InvalidInputException("Availability conflicts with existing schedule");
            }
        }
    }
    
    private boolean hasOverlap(CreateAvailabilityRequest request, ProviderAvailability existing) {
        // Check if time ranges overlap
        if (request.getStartTime().isBefore(existing.getEndTime()) && 
            request.getEndTime().isAfter(existing.getStartTime())) {
            
            // Check if dates overlap
            LocalDate requestEnd = request.getEndDate() != null ? request.getEndDate() : 
                                  request.getStartDate().plusMonths(3);
            LocalDate existingEnd = existing.getEndDate() != null ? existing.getEndDate() : 
                                   existing.getStartDate().plusMonths(3);
            
            return !request.getStartDate().isAfter(existingEnd) && 
                   !requestEnd.isBefore(existing.getStartDate());
        }
        return false;
    }
    
    private ProviderAvailability.RecurrencePattern parseRecurrencePattern(String pattern) {
        if (pattern == null) return ProviderAvailability.RecurrencePattern.NONE;
        
        try {
            return ProviderAvailability.RecurrencePattern.valueOf(pattern.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new InvalidInputException("Invalid recurrence pattern: " + pattern);
        }
    }
    
    private AvailabilitySearchResponse.SlotInfo convertToSlotInfo(AppointmentSlot slot) {
        AvailabilitySearchResponse.SlotInfo info = new AvailabilitySearchResponse.SlotInfo();
        info.setSlotId(slot.getId().toString());
        info.setDate(slot.getDate());
        info.setStartTime(slot.getStartTime());
        info.setEndTime(slot.getEndTime());
        info.setTimezone(slot.getTimezone());
        info.setPriceCents(slot.getPriceCents());
        return info;
    }
} 