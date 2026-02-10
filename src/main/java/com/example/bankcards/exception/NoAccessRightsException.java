package com.example.bankcards.exception;

public class NoAccessRightsException extends RuntimeException {
    public NoAccessRightsException(Long userId) {
        super("Пользователь с ID " + userId + " может проверять баланс только своих карт");
    }
}
