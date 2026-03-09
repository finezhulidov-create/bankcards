package com.example.bankcards.dto;

import jakarta.validation.constraints.*;
import org.springframework.security.access.method.P;

import java.time.LocalDate;

public record CardCreateRequest(
        @NotBlank(message = "Card data cannot be blank")
        @Size(min = 32, max = 520, message = "Incorrect lenght of encrypted data")
        String encriptedCardData,
        @NotBlank(message = "Last four digits are required")
        @Size(min = 4, max = 4, message = "There are must be 4 digits")
        @Pattern(regexp = "\\d{4}", message = "Must contain only 4 digits")
        String lastFourDigit,
        @NotBlank(message = "Card holder name cannot be blank")
        @Size(max = 100, message = "The name must contain max 100 letters.")
        String holderName,
        @NotNull(message = "Expire date is required")
        @Future(message = "Expire date should be in the future")
        LocalDate expireDate,
        @NotNull(message = "User ID cannot be null")
        Long userId
) {
}
