package com.example.bankcards.exception;

public class JwtAuthenticationException extends RuntimeException {
    public JwtAuthenticationException(String token) {
        super("Ошибка аутентификации: токен " + token+ " недействителен или просрочен");
    }
}
