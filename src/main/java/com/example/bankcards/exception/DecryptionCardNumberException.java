package com.example.bankcards.exception;

public class DecryptionCardNumberException extends RuntimeException {
    public DecryptionCardNumberException(String cardNumberEncrypted) {
        super("Ошибка дешифрования зашифрованного номера карты: " + cardNumberEncrypted);
    }
}
