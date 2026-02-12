package com.example.bankcards.security;

import com.example.bankcards.exception.DecryptionCardNumberException;
import com.example.bankcards.exception.EncryptionCardNumberException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;

@Service
@RequiredArgsConstructor
public class EncryptionService {

    private final SecretKey key;
    private final String ALGORITHM = "AES/GCM/NoPadding";
    private final int TAG_LENGTH = 128;
    private final int IV_LENGTH = 12;

    public String encryptCardNumber(String cardNumber) {
        try {
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            byte[] initialisationVector = new byte[IV_LENGTH];
            SecureRandom random = new SecureRandom();
            random.nextBytes(initialisationVector);
            GCMParameterSpec spec = new GCMParameterSpec(TAG_LENGTH,
                    initialisationVector);
            cipher.init(Cipher.ENCRYPT_MODE,
                    key,
                    spec);
            byte[] ciphertext = cipher.doFinal(cardNumber.getBytes(StandardCharsets.UTF_8));
            byte[] combined = new byte[initialisationVector.length + ciphertext.length];
            System.arraycopy(initialisationVector,
                    0,
                    combined,
                    0,
                    initialisationVector.length);
            System.arraycopy(ciphertext,
                    0,
                    combined,
                    initialisationVector.length,
                    ciphertext.length);

            return Base64.getEncoder()
                    .encodeToString(combined);
        } catch (Exception e) {
            throw new EncryptionCardNumberException(cardNumber);
        }
    }

    public String decryptCardNumber(String cardNumberEncrypted) {
        try {
            byte[] combined = Base64.getDecoder()
                    .decode(cardNumberEncrypted);
            byte[] initialisationVector = new byte[IV_LENGTH];
            byte[] ciphertext = new byte[combined.length - IV_LENGTH];
            System.arraycopy(combined,
                    0,
                    initialisationVector,
                    0,
                    initialisationVector.length);
            System.arraycopy(combined,
                    initialisationVector.length,
                    ciphertext,
                    0,
                    ciphertext.length);
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            GCMParameterSpec spec = new GCMParameterSpec(TAG_LENGTH,
                    initialisationVector);
            cipher.init(Cipher.DECRYPT_MODE,
                    key,
                    spec);
            byte[] plaintext = cipher.doFinal(ciphertext);
            return new String(plaintext,
                    StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new DecryptionCardNumberException(cardNumberEncrypted);
        }
    }
}
