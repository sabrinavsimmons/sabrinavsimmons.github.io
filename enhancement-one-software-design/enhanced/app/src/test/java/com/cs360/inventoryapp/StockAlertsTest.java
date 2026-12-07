package com.cs360.inventoryapp;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

// Unit tests for when a quantity change should trigger a stock alert.
// Low stock is 1 to 5; out of stock is 0.
public class StockAlertsTest {

    @Test
    public void droppingFromNormalToLowTriggersLowAlert() {
        assertEquals(StockAlerts.Level.LOW, StockAlerts.levelChange(10, 5));
    }

    @Test
    public void crossingTheExactThresholdTriggersLowAlert() {
        assertEquals(StockAlerts.Level.LOW, StockAlerts.levelChange(6, 5));
    }

    @Test
    public void stayingAboveTheThresholdTriggersNothing() {
        assertEquals(StockAlerts.Level.NONE, StockAlerts.levelChange(7, 6));
    }

    @Test
    public void droppingToZeroTriggersOutAlert() {
        assertEquals(StockAlerts.Level.OUT, StockAlerts.levelChange(10, 0));
    }

    @Test
    public void droppingFromLowToZeroTriggersOutAlert() {
        assertEquals(StockAlerts.Level.OUT, StockAlerts.levelChange(3, 0));
    }

    @Test
    public void movingWithinLowStockDoesNotRepeatTheAlert() {
        assertEquals(StockAlerts.Level.NONE, StockAlerts.levelChange(5, 3));
    }

    @Test
    public void stayingAtZeroDoesNotRepeatTheAlert() {
        assertEquals(StockAlerts.Level.NONE, StockAlerts.levelChange(0, 0));
    }

    @Test
    public void restockingNeverTriggersAnAlert() {
        assertEquals(StockAlerts.Level.NONE, StockAlerts.levelChange(0, 10));
        assertEquals(StockAlerts.Level.NONE, StockAlerts.levelChange(3, 10));
    }

    @Test
    public void newItemStartingLowTriggersLowAlert() {
        assertEquals(StockAlerts.Level.LOW, StockAlerts.levelChange(StockAlerts.NEW_ITEM, 2));
    }

    @Test
    public void newItemStartingAtZeroTriggersOutAlert() {
        assertEquals(StockAlerts.Level.OUT, StockAlerts.levelChange(StockAlerts.NEW_ITEM, 0));
    }

    @Test
    public void newItemWithNormalStockTriggersNothing() {
        assertEquals(StockAlerts.Level.NONE, StockAlerts.levelChange(StockAlerts.NEW_ITEM, 20));
    }
}