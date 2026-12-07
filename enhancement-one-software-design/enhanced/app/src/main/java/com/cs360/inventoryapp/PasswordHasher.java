package com.cs360.inventoryapp;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

// Hashes passwords with PBKDF2 and a random salt, so the database never stores
// a password in plain text. Hashing is deliberately slow to resist guessing attacks.
public final class PasswordHasher {

    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    // A balance between security and speed on mobile hardware; raise this
    // value as devices get faster
    private static final int ITERATIONS = 310_000;
    private static final int KEY_LENGTH_BITS = 256;
    private static final int SALT_LENGTH_BYTES = 16;

    private static final SecureRandom RANDOM = new SecureRandom();

    // The values stored in the users table for one password
    public static final class HashedPassword {
        public final String hash;
        public final String salt;

        HashedPassword(String hash, String salt) {
            this.hash = hash;
            this.salt = salt;
        }
    }

    private PasswordHasher() {
        // Utility class; not meant to be instantiated
    }

    // Creates a new random salt and hashes the password with it
    public static HashedPassword hashNewPassword(String password) {
        byte[] salt = new byte[SALT_LENGTH_BYTES];
        RANDOM.nextBytes(salt);
        byte[] hash = pbkdf2(password, salt);
        return new HashedPassword(encode(hash), encode(salt));
    }

    // Re-hashes the entered password with the stored salt and compares the results
    public static boolean verify(String password, String storedHash, String storedSalt) {
        byte[] expected = Base64.getDecoder().decode(storedHash);
        byte[] actual = pbkdf2(password, Base64.getDecoder().decode(storedSalt));
        // Constant-time comparison, so response time does not reveal how much matched
        return MessageDigest.isEqual(expected, actual);
    }

    private static byte[] pbkdf2(String password, byte[] salt) {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_LENGTH_BITS);
        try {
            return SecretKeyFactory.getInstance(ALGORITHM).generateSecret(spec).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            // Guaranteed on API 26 and up, so this indicates a broken device
            throw new IllegalStateException("Password hashing is unavailable", e);
        } finally {
            spec.clearPassword();
        }
    }

    private static String encode(byte[] bytes) {
        return Base64.getEncoder().encodeToString(bytes);
    }
}