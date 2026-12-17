package com.foodwaste.dto;

import com.foodwaste.entity.OrganizationType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record DonorRequest(
        @NotBlank String name,
        @NotNull OrganizationType organizationType,
        @NotBlank String phone,
        @NotBlank @Email String email,
        @NotBlank String address
) {
}
