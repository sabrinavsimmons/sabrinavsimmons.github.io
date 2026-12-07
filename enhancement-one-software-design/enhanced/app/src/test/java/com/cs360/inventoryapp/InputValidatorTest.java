package com.cs360.inventoryapp;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

// Unit tests for the shared input rules
public class InputValidatorTest {

    @Test
    public void blankRequiredFieldIsRejected() {
        assertEquals(InputValidator.Result.EMPTY, InputValidator.checkRequired("   "));
        assertEquals(InputValidator.Result.EMPTY, InputValidator.checkRequired(null));
    }

    @Test
    public void filledRequiredFieldIsAccepted() {
        assertEquals(InputValidator.Result.VALID, InputValidator.checkRequired("sabri"));
    }

    @Test
    public void itemNameAtLimitIsAccepted() {
        String name = "a".repeat(InputValidator.MAX_ITEM_NAME_LENGTH);
        assertEquals(InputValidator.Result.VALID, InputValidator.checkItemName(name));
    }

    @Test
    public void itemNameOverLimitIsRejected() {
        String name = "a".repeat(InputValidator.MAX_ITEM_NAME_LENGTH + 1);
        assertEquals(InputValidator.Result.TOO_LONG, InputValidator.checkItemName(name));
    }

    @Test
    public void validQuantitiesAreAccepted() {
        assertEquals(InputValidator.Result.VALID, InputValidator.checkQuantity("0"));
        assertEquals(InputValidator.Result.VALID, InputValidator.checkQuantity(" 25 "));
        assertEquals(InputValidator.Result.VALID, InputValidator.checkQuantity("999999"));
    }

    @Test
    public void nonNumericQuantityIsRejected() {
        assertEquals(InputValidator.Result.NOT_A_NUMBER, InputValidator.checkQuantity("12a"));
        assertEquals(InputValidator.Result.NOT_A_NUMBER, InputValidator.checkQuantity("-5"));
        assertEquals(InputValidator.Result.NOT_A_NUMBER, InputValidator.checkQuantity("2.5"));
    }

    @Test
    public void quantityThatWouldOverflowIsRejected() {
        // Ten digits is larger than an int can hold; this used to crash parseInt
        assertEquals(InputValidator.Result.OUT_OF_RANGE, InputValidator.checkQuantity("9999999999"));
        assertEquals(InputValidator.Result.OUT_OF_RANGE, InputValidator.checkQuantity("1000000"));
    }

    @Test
    public void validQuantityIsParsed() {
        assertEquals(42, InputValidator.parseQuantity("42"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void unvalidatedQuantityCannotBeParsed() {
        InputValidator.parseQuantity("abc");
    }
}