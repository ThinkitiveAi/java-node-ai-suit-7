package com.healthfirst.repository;

import com.healthfirst.model.AppointmentSlot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

public interface AppointmentSlotRepository extends JpaRepository<AppointmentSlot, UUID> {
    
    List<AppointmentSlot> findByProviderIdAndStatus(UUID providerId, AppointmentSlot.SlotStatus status);
    
    @Query("SELECT as FROM AppointmentSlot as WHERE as.providerId = :providerId " +
           "AND as.date = :date AND as.status = 'AVAILABLE' " +
           "AND ((as.startTime < :endTime AND as.endTime > :startTime))")
    List<AppointmentSlot> findConflictingSlots(
            @Param("providerId") UUID providerId,
            @Param("date") LocalDate date,
            @Param("startTime") LocalTime startTime,
            @Param("endTime") LocalTime endTime
    );
    
    @Query("SELECT as FROM AppointmentSlot as WHERE as.providerId = :providerId " +
           "AND as.date BETWEEN :startDate AND :endDate " +
           "AND as.status = 'AVAILABLE' " +
           "ORDER BY as.date, as.startTime")
    List<AppointmentSlot> findAvailableSlotsByDateRange(
            @Param("providerId") UUID providerId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );
    
    @Query("SELECT as FROM AppointmentSlot as WHERE as.status = 'AVAILABLE' " +
           "AND as.date BETWEEN :startDate AND :endDate " +
           "AND (:location IS NULL OR as.location LIKE %:location%) " +
           "AND (:appointmentType IS NULL OR as.appointmentType = :appointmentType) " +
           "AND (:maxPriceCents IS NULL OR as.priceCents <= :maxPriceCents) " +
           "ORDER BY as.date, as.startTime")
    List<AppointmentSlot> searchAvailableSlots(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("location") String location,
            @Param("appointmentType") String appointmentType,
            @Param("maxPriceCents") Long maxPriceCents
    );
    
    @Query("SELECT COUNT(as) > 0 FROM AppointmentSlot as WHERE as.availabilityId = :availabilityId " +
           "AND as.status IN ('BOOKED', 'COMPLETED')")
    boolean hasBookedSlots(@Param("availabilityId") UUID availabilityId);
} 