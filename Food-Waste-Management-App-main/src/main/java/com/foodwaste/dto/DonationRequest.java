package com.foodwaste.dto;

import com.foodwaste.entity.FoodType;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDateTime;

public record DonationRequest(
        @NotNull @Positive Long donorId,
        @NotBlank String foodName,
        @NotNull FoodType foodType,
        @NotNull @Positive Double quantityKg,
        @NotBlank String pickupLocation,
        @NotNull @Future LocalDateTime expiryTime
) {
}
