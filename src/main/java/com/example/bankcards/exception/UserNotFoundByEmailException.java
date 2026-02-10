package com.example.bankcards.exception;

public class UserNotFoundByEmailException extends RuntimeException {
    public UserNotFoundByEmailException(String email) {
        super("Пользователь с email " + email + " не найден");
    }
}
