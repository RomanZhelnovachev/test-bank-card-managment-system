package com.example.bankcards.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record CreateCardRequest(

        @NotBlank(message = "Номер карты обязателен")
        String cardNumber,

        @NotNull(message = "ID пользователя обязателен")
        Long userId,

        @Pattern(regexp = "\\d{2}/\\d{2}", message = "Срок действия карты должен быть в формате MM/YY")
        String validityPeriod) {
}
