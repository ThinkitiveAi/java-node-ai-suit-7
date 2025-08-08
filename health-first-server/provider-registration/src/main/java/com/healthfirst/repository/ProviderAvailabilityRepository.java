package com.healthfirst.repository;

import com.healthfirst.model.ProviderAvailability;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface ProviderAvailabilityRepository extends JpaRepository<ProviderAvailability, UUID> {
    
    List<ProviderAvailability> findByProviderIdAndStatus(UUID providerId, ProviderAvailability.AvailabilityStatus status);
    
    @Query("SELECT pa FROM ProviderAvailability pa WHERE pa.providerId = :providerId " +
           "AND pa.startDate <= :endDate AND (pa.endDate IS NULL OR pa.endDate >= :startDate) " +
           "AND pa.status = :status")
    List<ProviderAvailability> findByProviderIdAndDateRangeAndStatus(
            @Param("providerId") UUID providerId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("status") ProviderAvailability.AvailabilityStatus status
    );
    
    @Query("SELECT pa FROM ProviderAvailability pa WHERE pa.providerId = :providerId " +
           "AND pa.startDate <= :endDate AND (pa.endDate IS NULL OR pa.endDate >= :startDate)")
    List<ProviderAvailability> findByProviderIdAndDateRange(
            @Param("providerId") UUID providerId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );
} 