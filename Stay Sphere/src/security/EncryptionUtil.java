package security;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * EncryptionUtil
 *
 * Provides AES-based encryption and decryption for secure password storage or sensitive data.
 * Uses a 128-bit AES key (fixed for simplicity — ideally load from environment/config file).
 */
public final class EncryptionUtil {

    // ⚠ Change this secret key — must be exactly 16 chars for AES-128
    private static final String SECRET_KEY = "StaySphereKey123";

    private EncryptionUtil() {} // Prevent instantiation

    /**
     * Encrypts a plain text string using AES and Base64 encoding.
     *
     * @param plaintext The text to encrypt
     * @return Base64 encoded encrypted string
     */
    public static String encrypt(String plaintext) {
        if (plaintext == null || plaintext.isEmpty()) return null;
        try {
            SecretKeySpec key = new SecretKeySpec(SECRET_KEY.getBytes(StandardCharsets.UTF_8), "AES");
            Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
            cipher.init(Cipher.ENCRYPT_MODE, key);

            byte[] encryptedBytes = cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(encryptedBytes);

        } catch (Exception e) {
            System.err.println("[EncryptionUtil] Encryption error: " + e.getMessage());
            return null;
        }
    }

    /**
     * Decrypts an AES-encrypted Base64 string back to plain text.
     *
     * @param ciphertext The encrypted Base64 text
     * @return Decrypted plain text string
     */
    public static String decrypt(String ciphertext) {
        if (ciphertext == null || ciphertext.isEmpty()) return null;
        try {
            SecretKeySpec key = new SecretKeySpec(SECRET_KEY.getBytes(StandardCharsets.UTF_8), "AES");
            Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
            cipher.init(Cipher.DECRYPT_MODE, key);

            byte[] decodedBytes = Base64.getDecoder().decode(ciphertext);
            byte[] decryptedBytes = cipher.doFinal(decodedBytes);

            return new String(decryptedBytes, StandardCharsets.UTF_8);

        } catch (Exception e) {
            System.err.println("[EncryptionUtil] Decryption error: " + e.getMessage());
            return null;
        }
    }
}
