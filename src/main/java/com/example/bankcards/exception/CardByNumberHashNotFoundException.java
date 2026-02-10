package com.example.bankcards.exception;

public class CardByNumberHashNotFoundException extends RuntimeException {
    public CardByNumberHashNotFoundException(String cardNumberHash) {
        super("Карта с хешом номера " + cardNumberHash + " не найдена");
    }
}
