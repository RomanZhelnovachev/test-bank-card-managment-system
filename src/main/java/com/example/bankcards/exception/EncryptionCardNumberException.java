package com.example.bankcards.exception;

import com.example.bankcards.util.CardUtil;

public class EncryptionCardNumberException extends RuntimeException {
    public EncryptionCardNumberException(String cardNumber) {
        super("Ошибка шифрования номера карты " + CardUtil.getHashCardNumber(cardNumber));
    }
}
