package com.example.bankcards.exception;

public class CardActivateException extends RuntimeException {
    public CardActivateException(Long id) {
        super("Срок действия карты с ID " + id + " истёк. Невозможно активировать");
    }
}
