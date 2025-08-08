package com.healthfirst.controller;

import com.healthfirst.dto.AvailabilitySearchRequest;
import com.healthfirst.dto.AvailabilitySearchResponse;
import com.healthfirst.dto.CreateAvailabilityRequest;
import com.healthfirst.model.AppointmentSlot;
import com.healthfirst.model.ProviderAvailability;
import com.healthfirst.service.AvailabilityService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/provider")
public class ProviderAvailabilityController {
    
    private final AvailabilityService availabilityService;
    
    public ProviderAvailabilityController(AvailabilityService availabilityService) {
        this.availabilityService = availabilityService;
    }
    
    @PostMapping("/availability")
    public ResponseEntity<?> createAvailability(@Valid @RequestBody CreateAvailabilityRequest request) {
        ProviderAvailability availability = availabilityService.createAvailability(request);
        
        Map<String, Object> data = new HashMap<>();
        data.put("availability_id", availability.getId().toString());
        data.put("provider_id", availability.getProviderId().toString());
        data.put("start_date", availability.getStartDate());
        data.put("end_date", availability.getEndDate());
        data.put("is_recurring", availability.isRecurring());
        data.put("status", availability.getStatus().name());
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "Availability created successfully");
        result.put("data", data);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }
    
    @PutMapping("/availability/{slotId}")
    public ResponseEntity<?> updateSlot(@PathVariable String slotId,
                                       @RequestParam LocalTime startTime,
                                       @RequestParam LocalTime endTime,
                                       @RequestParam(required = false) Long priceCents,
                                       @RequestParam(required = false) String notes) {
        UUID slotUuid = UUID.fromString(slotId);
        AppointmentSlot updatedSlot = availabilityService.updateSlot(slotUuid, startTime, endTime, priceCents, notes);
        
        Map<String, Object> data = new HashMap<>();
        data.put("slot_id", updatedSlot.getId().toString());
        data.put("start_time", updatedSlot.getStartTime());
        data.put("end_time", updatedSlot.getEndTime());
        data.put("price_cents", updatedSlot.getPriceCents());
        data.put("notes", updatedSlot.getNotes());
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "Slot updated successfully");
        result.put("data", data);
        
        return ResponseEntity.ok(result);
    }
    
    @DeleteMapping("/availability/{availabilityId}")
    public ResponseEntity<?> deleteAvailability(@PathVariable String availabilityId,
                                               @RequestParam(defaultValue = "false") boolean deleteRecurring) {
        UUID availabilityUuid = UUID.fromString(availabilityId);
        availabilityService.deleteAvailability(availabilityUuid, deleteRecurring);
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "Availability deleted successfully");
        
        return ResponseEntity.ok(result);
    }
    
    @GetMapping("/{providerId}/availability")
    public ResponseEntity<?> getProviderAvailability(@PathVariable String providerId,
                                                    @RequestParam LocalDate startDate,
                                                    @RequestParam LocalDate endDate) {
        UUID providerUuid = UUID.fromString(providerId);
        List<AppointmentSlot> slots = availabilityService.getProviderAvailability(providerUuid, startDate, endDate);
        
        Map<String, Object> data = new HashMap<>();
        data.put("provider_id", providerId);
        data.put("start_date", startDate);
        data.put("end_date", endDate);
        data.put("slots", slots.stream().map(this::convertSlotToMap).toList());
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "Provider availability retrieved successfully");
        result.put("data", data);
        
        return ResponseEntity.ok(result);
    }
    
    @GetMapping("/availability/search")
    public ResponseEntity<?> searchAvailability(@Valid AvailabilitySearchRequest request) {
        List<AvailabilitySearchResponse> results = availabilityService.searchAvailability(request);
        
        Map<String, Object> data = new HashMap<>();
        data.put("search_criteria", request);
        data.put("results", results);
        data.put("total_providers", results.size());
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "Availability search completed successfully");
        result.put("data", data);
        
        return ResponseEntity.ok(result);
    }
    
    private Map<String, Object> convertSlotToMap(AppointmentSlot slot) {
        Map<String, Object> slotMap = new HashMap<>();
        slotMap.put("slot_id", slot.getId().toString());
        slotMap.put("date", slot.getDate());
        slotMap.put("start_time", slot.getStartTime());
        slotMap.put("end_time", slot.getEndTime());
        slotMap.put("timezone", slot.getTimezone());
        slotMap.put("price_cents", slot.getPriceCents());
        slotMap.put("location", slot.getLocation());
        slotMap.put("appointment_type", slot.getAppointmentType());
        slotMap.put("status", slot.getStatus().name());
        return slotMap;
    }
} 