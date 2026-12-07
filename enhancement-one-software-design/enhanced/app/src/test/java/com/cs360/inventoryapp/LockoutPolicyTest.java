package com.cs360.inventoryapp;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

// Unit tests for the login lockout rules
public class LockoutPolicyTest {

    private static final long NOW = 1_000_000L;

    @Test
    public void newUsernameIsNotLocked() {
        assertFalse(LockoutPolicy.isLocked(LockoutPolicy.NONE, NOW));
    }

    @Test
    public void fourFailuresDoNotLock() {
        LockoutPolicy.Attempts attempts = LockoutPolicy.NONE;
        for (int i = 0; i < 4; i++) {
            attempts = LockoutPolicy.afterFailure(attempts, NOW);
        }
        assertEquals(4, attempts.failedCount);
        assertFalse(LockoutPolicy.isLocked(attempts, NOW));
    }

    @Test
    public void fifthFailureLocks() {
        LockoutPolicy.Attempts attempts = LockoutPolicy.NONE;
        for (int i = 0; i < LockoutPolicy.MAX_FAILED_ATTEMPTS; i++) {
            attempts = LockoutPolicy.afterFailure(attempts, NOW);
        }
        assertTrue(LockoutPolicy.isLocked(attempts, NOW));
        assertTrue(LockoutPolicy.isLocked(attempts, NOW + LockoutPolicy.LOCKOUT_MILLIS - 1));
    }

    @Test
    public void lockEndsAfterLockoutPeriod() {
        LockoutPolicy.Attempts attempts = LockoutPolicy.NONE;
        for (int i = 0; i < LockoutPolicy.MAX_FAILED_ATTEMPTS; i++) {
            attempts = LockoutPolicy.afterFailure(attempts, NOW);
        }
        assertFalse(LockoutPolicy.isLocked(attempts, NOW + LockoutPolicy.LOCKOUT_MILLIS));
        // The count was reset, so the user gets five fresh attempts
        assertEquals(0, attempts.failedCount);
    }
}