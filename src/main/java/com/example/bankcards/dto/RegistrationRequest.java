package com.example.bankcards.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegistrationRequest(
        @NotBlank(message = "Email is required")
        @Email(message = "Incorrect email Format")
        String email,
        @NotBlank
        @Size
        @Pattern(
                regexp = "[a-zA-Z0-9_]+$",
                message = "The username must contain only Latin letters, numbers, and underscores"           )
        String username,
        @NotBlank(message = "Password cannot be blank")
        @Size(min = 8, message = "Password minimum size is 8")
        @Pattern(
                regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).+$",
                message = "The password must contain uppercase, lowercase letters and numbers"                   )
        String password
) {
}
