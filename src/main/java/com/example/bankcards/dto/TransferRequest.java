package com.example.bankcards.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record TransferRequest(

        @NotNull(message = "ID пользователя обязателен")
        Long userId,

        @NotBlank(message = "Номер исходной карты обязателен")
        String fromCardNumber,

        @NotBlank(message = "Номер целевой карты обязателен")
        String toCardNumber,

        @DecimalMin(value = "0.01", message = "Сумма перевода должна быть больше нуля")
        BigDecimal amount) {
}
