package com.cs360.inventoryapp;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

// Unit tests confirming passwords are salted, hashed, and verified correctly
public class PasswordHasherTest {

    @Test
    public void correctPasswordVerifies() {
        PasswordHasher.HashedPassword stored = PasswordHasher.hashNewPassword("password123");
        assertTrue(PasswordHasher.verify("password123", stored.hash, stored.salt));
    }

    @Test
    public void wrongPasswordFails() {
        PasswordHasher.HashedPassword stored = PasswordHasher.hashNewPassword("password123");
        assertFalse(PasswordHasher.verify("password124", stored.hash, stored.salt));
    }

    @Test
    public void passwordsAreCaseSensitive() {
        PasswordHasher.HashedPassword stored = PasswordHasher.hashNewPassword("password123");
        assertFalse(PasswordHasher.verify("Password123", stored.hash, stored.salt));
    }

    @Test
    public void samePasswordGetsDifferentSaltAndHash() {
        PasswordHasher.HashedPassword first = PasswordHasher.hashNewPassword("password123");
        PasswordHasher.HashedPassword second = PasswordHasher.hashNewPassword("password123");
        assertNotEquals(first.salt, second.salt);
        assertNotEquals(first.hash, second.hash);
    }
}