package com.example.bankcards.exception;

public class CardAlreadyExistsException extends RuntimeException {
    public CardAlreadyExistsException(String maskCardNumber) {
        super("Карта " + maskCardNumber + " уже существует");
    }
}
