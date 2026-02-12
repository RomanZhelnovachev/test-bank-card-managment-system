package com.example.bankcards.exception;

public class DotenvNotFoundException extends RuntimeException {
    public DotenvNotFoundException(String message) {
        super(message);
    }
}
