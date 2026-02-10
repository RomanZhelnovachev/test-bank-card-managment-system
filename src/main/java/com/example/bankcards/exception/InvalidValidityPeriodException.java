package com.example.bankcards.exception;

public class InvalidValidityPeriodException extends RuntimeException {
    public InvalidValidityPeriodException(String validityPeriod) {
        super("Неверный формат: " + validityPeriod + ", ожидается ММ/ГГ");
    }
}
