package com.example.bankcards.dto;

import com.example.bankcards.entity.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UserUpdateRequest(
        @Email(message = "Email must be valid")
        @Size(max = 100, message = "Email must be less than 100 characters")
        @NotNull
        String email,
        @Size(min = 3, max = 30, message = "Username must be between 3 and 30 characters")
        @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "Username must contain only letters, numbers and underscores")
        String username,
        String password,
        @Pattern(regexp = "^(USER|ADMIN)$", message = "Role must be either USER or ADMIN)")
        String role
) {
}
