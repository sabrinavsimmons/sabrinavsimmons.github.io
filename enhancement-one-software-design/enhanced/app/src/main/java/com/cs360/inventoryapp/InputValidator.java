package com.cs360.inventoryapp;

// Shared input rules for every screen. Validation lives here, in the logic
// layer, instead of depending on layout settings such as maxLength or a number
// keyboard, so the rules can be unit tested and cannot be bypassed by a layout change.
public final class InputValidator {

    public static final int MAX_ITEM_NAME_LENGTH = 40;
    public static final int MAX_QUANTITY = 999_999;

    // Longest digit string checked before parsing; anything longer is already
    // out of range, and skipping the parse prevents integer overflow
    private static final int MAX_QUANTITY_DIGITS = 7;

    public enum Result {
        VALID,
        EMPTY,
        TOO_LONG,
        NOT_A_NUMBER,
        OUT_OF_RANGE
    }

    private InputValidator() {
        // Utility class; not meant to be instantiated
    }

    // Any required field, such as a username or password, must not be blank
    public static Result checkRequired(String value) {
        return isBlank(value) ? Result.EMPTY : Result.VALID;
    }

    // Item names are required and limited to MAX_ITEM_NAME_LENGTH characters
    public static Result checkItemName(String name) {
        if (isBlank(name)) {
            return Result.EMPTY;
        }
        String trimmed = name.trim();
        // Each character, including emoji and accented letters, counts as one
        if (trimmed.codePointCount(0, trimmed.length()) > MAX_ITEM_NAME_LENGTH) {
            return Result.TOO_LONG;
        }
        return Result.VALID;
    }

    // Quantities must be whole numbers from 0 to MAX_QUANTITY
    public static Result checkQuantity(String text) {
        if (isBlank(text)) {
            return Result.EMPTY;
        }
        String trimmed = text.trim();
        if (!trimmed.matches("[0-9]+")) {
            return Result.NOT_A_NUMBER;
        }
        if (trimmed.length() > MAX_QUANTITY_DIGITS) {
            return Result.OUT_OF_RANGE;
        }
        if (Long.parseLong(trimmed) > MAX_QUANTITY) {
            return Result.OUT_OF_RANGE;
        }
        return Result.VALID;
    }

    // Converts a quantity that has already passed checkQuantity
    public static int parseQuantity(String text) {
        if (checkQuantity(text) != Result.VALID) {
            throw new IllegalArgumentException("Quantity must be validated before parsing");
        }
        return Integer.parseInt(text.trim());
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}