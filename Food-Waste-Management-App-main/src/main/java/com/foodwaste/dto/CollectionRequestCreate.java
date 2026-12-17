package com.foodwaste.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CollectionRequestCreate(@NotNull @Positive Long ngoId) {
}
