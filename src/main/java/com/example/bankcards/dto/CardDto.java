package com.example.bankcards.dto;

import com.example.bankcards.entity.Status;

import java.math.BigDecimal;

public record CardDto(String maskCardNumber, String cardOwner, String validityPeriod, Status status, BigDecimal balance) {
}
