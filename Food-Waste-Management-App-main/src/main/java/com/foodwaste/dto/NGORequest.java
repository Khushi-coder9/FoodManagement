package com.foodwaste.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record NGORequest(
        @NotBlank String name,
        @NotBlank String contactPerson,
        @NotBlank String phone,
        @NotBlank @Email String email,
        @NotBlank String address
) {
}
