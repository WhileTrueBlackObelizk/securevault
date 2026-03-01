package com.securevault.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("EncryptionService — AES-256-GCM")
class EncryptionServiceTest {

    private EncryptionService service;

    @BeforeEach
    void setUp() {
        // 32-byte key encoded as Base64
        byte[] key = new byte[32];
        for (int i = 0; i < 32; i++) key[i] = (byte) (i + 1);
        String base64Key = Base64.getEncoder().encodeToString(key);
        service = new EncryptionService(base64Key);
    }

    @Test
    @DisplayName("encrypt → decrypt round-trip preserves plaintext")
    void encryptDecryptRoundTrip() {
        String plaintext = "SuperS3cret!@#$%";

        EncryptionService.EncryptedPayload payload = service.encrypt(plaintext);
        String decrypted = service.decrypt(payload.ciphertext(), payload.iv());

        assertEquals(plaintext, decrypted);
    }

    @Test
    @DisplayName("same plaintext produces different ciphertext (random IV)")
    void randomIvProducesDifferentCiphertext() {
        String plaintext = "password123";

        EncryptionService.EncryptedPayload p1 = service.encrypt(plaintext);
        EncryptionService.EncryptedPayload p2 = service.encrypt(plaintext);

        assertNotEquals(p1.ciphertext(), p2.ciphertext(), "Ciphertext should differ due to random IV");
        assertNotEquals(p1.iv(), p2.iv(), "IVs should differ");
    }

    @Test
    @DisplayName("decryption with wrong IV throws exception")
    void wrongIvThrowsException() {
        EncryptionService.EncryptedPayload payload = service.encrypt("secret");
        String wrongIv = Base64.getEncoder().encodeToString(new byte[12]);

        assertThrows(RuntimeException.class, () ->
                service.decrypt(payload.ciphertext(), wrongIv)
        );
    }

    @Test
    @DisplayName("handles empty string encryption")
    void encryptEmptyString() {
        EncryptionService.EncryptedPayload payload = service.encrypt("");
        String decrypted = service.decrypt(payload.ciphertext(), payload.iv());

        assertEquals("", decrypted);
    }

    @Test
    @DisplayName("handles unicode content")
    void encryptUnicode() {
        String plaintext = "Passwört: 日本語 🔐";

        EncryptionService.EncryptedPayload payload = service.encrypt(plaintext);
        String decrypted = service.decrypt(payload.ciphertext(), payload.iv());

        assertEquals(plaintext, decrypted);
    }
}
