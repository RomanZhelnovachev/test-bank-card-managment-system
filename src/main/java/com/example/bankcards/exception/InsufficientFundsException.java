package com.example.bankcards.exception;

import java.math.BigDecimal;

public class InsufficientFundsException extends RuntimeException {
    public InsufficientFundsException(BigDecimal amount) {
        super("На карте не хватает средств, нет суммы " + amount);
    }
}
