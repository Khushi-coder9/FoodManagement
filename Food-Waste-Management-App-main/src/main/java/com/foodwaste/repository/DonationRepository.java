package com.foodwaste.repository;

import com.foodwaste.entity.Donation;
import com.foodwaste.entity.DonationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;

public interface DonationRepository extends JpaRepository<Donation, Long> {
    List<Donation> findByStatusAndExpiryTimeAfterOrderByCreatedAtDesc(
            DonationStatus status, LocalDateTime currentTime);

    long countByStatus(DonationStatus status);

    @Query("SELECT COALESCE(SUM(d.quantityKg), 0.0) FROM Donation d")
    Double sumAllQuantities();

    @Query("SELECT COALESCE(SUM(d.quantityKg), 0.0) FROM Donation d WHERE d.status = :status")
    Double sumQuantitiesByStatus(DonationStatus status);
}
