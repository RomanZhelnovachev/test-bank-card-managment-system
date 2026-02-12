package com.example.bankcards.util;

import com.example.bankcards.entity.User;
import com.example.bankcards.exception.InvalidValidityPeriodException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HexFormat;

public class CardUtil {

    public static String getLastNumberCard(String cardNumber) {
        return cardNumber.substring(cardNumber.length() - 4);
    }

    public static String maskCardNumber(String lastNumberCard) {
        return "**** **** **** " + lastNumberCard;
    }

    public static String getHashCardNumber(String cardNumber) {
        try {
            MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");
            byte[] digest = messageDigest.digest(cardNumber.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of()
                    .formatHex(digest);
        } catch (Exception e) {
            throw new RuntimeException("Unable to hash card number",
                    e);
        }
    }

    public static String getCardOwner(User user){
        return user.getFirstName() + " " + user.getLastName();
    }

    public static String formatValidityPeriod(LocalDate validityPeriod) {
        return validityPeriod.format(DateTimeFormatter.ofPattern("MM/yy"));
    }

    public static LocalDate parseValidityPeriod(String validityPeriod) {
        if (validityPeriod == null || !validityPeriod.matches("\\d{2}/\\d{2}")) {
            throw new InvalidValidityPeriodException(validityPeriod);
        }
        String[] parts = validityPeriod.split("/");
        int month = Integer.parseInt(parts[0]);
        int year = 2000 + Integer.parseInt(parts[1]);
        return LocalDate.of(year, month, 1);
    }
}
