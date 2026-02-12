package com.example.bankcards.exception;

import java.math.BigDecimal;

public class AmountException extends RuntimeException {
    public AmountException(BigDecimal amount) {
        super(amount + " некорректная сумма перевода. Должна быть больше 0");
    }
}
