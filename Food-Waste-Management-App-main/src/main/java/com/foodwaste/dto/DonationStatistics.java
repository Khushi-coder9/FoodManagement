package com.foodwaste.dto;

public record DonationStatistics(
        long totalDonationsCount,
        double totalQuantityKg,
        long collectedDonationsCount,
        double collectedQuantityKg
) {
}
