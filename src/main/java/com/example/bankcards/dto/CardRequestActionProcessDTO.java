package com.example.bankcards.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CardRequestActionProcessDTO(
        boolean approved,
        @Size(max = 500, message = "Admin comment must not exeed 500 characters ")
        @Pattern(regexp = "[a-zA-Z0-9,\\.\\-\\s]*$", message = "Admin comment must contains only alphanumeric characters, spaces, commas, dots, and hyphens")
        String adminComment


) {
}
