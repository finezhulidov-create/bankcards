package com.example.bankcards.dto;

import jakarta.validation.constraints.NotBlank;

public record RequestTokenRefresh(
        @NotBlank(message = "Token cannot be blank")
        String refreshToken
) {
}
