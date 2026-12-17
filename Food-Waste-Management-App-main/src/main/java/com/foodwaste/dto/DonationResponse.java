package com.foodwaste.dto;

import com.foodwaste.entity.Donation;
import com.foodwaste.entity.DonationStatus;
import com.foodwaste.entity.FoodType;
import java.time.LocalDateTime;

public record DonationResponse(
        Long id,
        Long donorId,
        String donorName,
        String foodName,
        FoodType foodType,
        Double quantityKg,
        String pickupLocation,
        LocalDateTime expiryTime,
        DonationStatus status,
        LocalDateTime createdAt
) {
    public static DonationResponse from(Donation donation) {
        return new DonationResponse(
                donation.getId(),
                donation.getDonor().getId(),
                donation.getDonor().getName(),
                donation.getFoodName(),
                donation.getFoodType(),
                donation.getQuantityKg(),
                donation.getPickupLocation(),
                donation.getExpiryTime(),
                donation.getStatus(),
                donation.getCreatedAt()
        );
    }
}
