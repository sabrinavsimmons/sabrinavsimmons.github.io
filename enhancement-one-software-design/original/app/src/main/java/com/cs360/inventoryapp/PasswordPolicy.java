package com.cs360.inventoryapp;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

// Password rules for new accounts: a minimum length, a blocklist of common
// passwords, and screening for predictable content. Following NIST guidance,
// there are no rules requiring specific character types, since length and
// unpredictability make passwords stronger than forced complexity does.
public final class PasswordPolicy {

    public static final int MIN_LENGTH = 8;

    // Shortest username worth screening for; shorter names would block too
    // many ordinary passwords that happen to contain those letters
    private static final int MIN_SCREENED_USERNAME_LENGTH = 3;
    private static final String APP_NAME = "inventory";

    public enum Result {
        ACCEPTABLE,
        TOO_SHORT,
        TOO_COMMON,
        TOO_PREDICTABLE
    }

    // Entries are real-world weak passwords, so they intentionally fail spell checking
    @SuppressWarnings("SpellCheckingInspection")
    private static final Set<String> COMMON_PASSWORDS = new HashSet<>(Arrays.asList(
            "password",
            "password1",
            "password123",
            "passw0rd",
            "12345678",
            "123456789",
            "1234567890",
            "qwerty123",
            "qwertyuiop",
            "iloveyou",
            "sunshine",
            "princess",
            "football",
            "baseball",
            "welcome1",
            "letmein1",
            "admin123",
            "abcdefgh",
            "trustno1"
    ));

    private PasswordPolicy() {
        // Utility class; not meant to be instantiated
    }

    // Checks a proposed password for a new account
    public static Result check(String username, String password) {
        // Each character, including emoji and accented letters, counts as one
        if (password.codePointCount(0, password.length()) < MIN_LENGTH) {
            return Result.TOO_SHORT;
        }

        String lowerPassword = password.toLowerCase(Locale.ROOT);
        if (COMMON_PASSWORDS.contains(lowerPassword) || isOneRepeatedCharacter(lowerPassword)) {
            return Result.TOO_COMMON;
        }

        String lowerUsername = username.toLowerCase(Locale.ROOT);
        boolean containsUsername = lowerUsername.length() >= MIN_SCREENED_USERNAME_LENGTH
                && lowerPassword.contains(lowerUsername);
        if (containsUsername || lowerPassword.contains(APP_NAME)) {
            return Result.TOO_PREDICTABLE;
        }

        return Result.ACCEPTABLE;
    }

    // Catches passwords made of one repeated character, which meet the
    // length minimum but add no strength
    private static boolean isOneRepeatedCharacter(String password) {
        return password.chars().distinct().count() == 1;
    }
}