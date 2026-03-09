package com.example.bankcards.dto;

import com.example.bankcards.entity.CardActionType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CardRequestActionCreateDTO(
        @Size(max = 500, message = "The comment should be no more than 500 characters long")
        String userComment,
        @NotNull(message = "Action type must be specified")
        CardActionType action
) {
}
