package com.cs360.inventoryapp;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

// Unit tests for the stock level rules that drive grid colors and SMS alerts
public class InventoryItemTest {

    @Test
    public void zeroIsOutOfStockAndNotLow() {
        assertTrue(InventoryItem.isOutOfStock(0));
        assertFalse(InventoryItem.isLowStock(0));
    }

    @Test
    public void oneThroughThresholdIsLowStock() {
        assertTrue(InventoryItem.isLowStock(1));
        assertTrue(InventoryItem.isLowStock(InventoryItem.LOW_STOCK_THRESHOLD));
    }

    @Test
    public void aboveThresholdIsNormalStock() {
        int normal = InventoryItem.LOW_STOCK_THRESHOLD + 1;
        assertFalse(InventoryItem.isLowStock(normal));
        assertFalse(InventoryItem.isOutOfStock(normal));
    }
}