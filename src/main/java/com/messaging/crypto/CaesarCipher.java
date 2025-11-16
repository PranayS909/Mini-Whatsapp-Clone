package com.messaging.crypto;

/**
 * Simple Caesar cipher utility for encryption/decryption
 * Uses a shift value to encrypt and decrypt messages
 */
public class CaesarCipher {
    
    /**
     * Fixed shift value for Caesar cipher (shared by all users)
     */
    public static final int SHIFT = 3;
    
    /**
     * Encrypt a message using Caesar cipher
     * @param message Plain text message
     * @param shift Shift value (number of positions to shift)
     * @return Encrypted message
     */
    public static String encrypt(String message, int shift) {
        if (message == null || message.isEmpty()) {
            return message;
        }
        
        StringBuilder encrypted = new StringBuilder();
        shift = shift % 26; // Normalize shift to 0-25
        
        for (char c : message.toCharArray()) {
            if (Character.isLetter(c)) {
                char base = Character.isUpperCase(c) ? 'A' : 'a';
                char shifted = (char) ((c - base + shift + 26) % 26 + base);
                encrypted.append(shifted);
            } else {
                encrypted.append(c); // Keep non-letters as-is
            }
        }
        
        return encrypted.toString();
    }
    
    /**
     * Decrypt a message using Caesar cipher
     * @param encryptedMessage Encrypted message
     * @param shift Shift value (same as used for encryption)
     * @return Decrypted plain text message
     */
    public static String decrypt(String encryptedMessage, int shift) {
        // Decryption is just encryption with negative shift
        return encrypt(encryptedMessage, -shift);
    }
}

