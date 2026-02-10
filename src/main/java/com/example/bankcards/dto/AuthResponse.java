package com.example.bankcards.dto;

import jakarta.validation.constraints.NotBlank;

public record AuthResponse(

        @NotBlank String token,

        @NotBlank String role) {
}
