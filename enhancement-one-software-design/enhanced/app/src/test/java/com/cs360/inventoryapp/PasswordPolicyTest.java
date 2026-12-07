package com.cs360.inventoryapp;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

// Unit tests for the new-account password rules. Test inputs are intentionally
// weak or unusual passwords, so they fail spell checking.
@SuppressWarnings("SpellCheckingInspection")
public class PasswordPolicyTest {

    @Test
    public void shortPasswordIsRejected() {
        assertEquals(PasswordPolicy.Result.TOO_SHORT,
                PasswordPolicy.check("sabri", "short"));
    }

    @Test
    public void commonPasswordIsRejected() {
        assertEquals(PasswordPolicy.Result.TOO_COMMON,
                PasswordPolicy.check("sabri", "Password123"));
    }

    @Test
    public void repeatedCharacterIsRejected() {
        assertEquals(PasswordPolicy.Result.TOO_COMMON,
                PasswordPolicy.check("sabri", "aaaaaaaa"));
    }

    @Test
    public void passwordContainingUsernameIsRejected() {
        assertEquals(PasswordPolicy.Result.TOO_PREDICTABLE,
                PasswordPolicy.check("sabri", "sabri2026"));
    }

    @Test
    public void passwordContainingAppNameIsRejected() {
        assertEquals(PasswordPolicy.Result.TOO_PREDICTABLE,
                PasswordPolicy.check("sabri", "inventory1"));
    }

    @Test
    public void uniquePasswordIsAccepted() {
        assertEquals(PasswordPolicy.Result.ACCEPTABLE,
                PasswordPolicy.check("sabri", "blue forklift"));
    }

    @Test
    public void noCharacterTypeRulesAreRequired() {
        // All lowercase, no numbers or symbols, still acceptable
        assertEquals(PasswordPolicy.Result.ACCEPTABLE,
                PasswordPolicy.check("sabri", "quietroom"));
    }
}