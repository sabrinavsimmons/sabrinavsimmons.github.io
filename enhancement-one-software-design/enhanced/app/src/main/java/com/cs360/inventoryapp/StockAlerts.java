package com.cs360.inventoryapp;

import android.content.Context;
import android.view.View;

import com.google.android.material.snackbar.Snackbar;

// Decides when a quantity change should trigger a stock alert, posts a
// notification when permitted, and always shows an in-app message
public final class StockAlerts {

    // Used as the "previous quantity" for a brand-new item, so a new item
    // that starts low or at zero triggers its alert immediately
    public static final int NEW_ITEM = Integer.MAX_VALUE;

    // Which alert, if any, a quantity change should trigger
    public enum Level {
        NONE,
        LOW,
        OUT
    }

    private StockAlerts() {
        // Utility class; not meant to be instantiated
    }

    // Pure decision logic with no Android code, so it can be unit tested.
    // Alerts only when stock crosses a level going down, never on restocking
    // or for an item that was already at that level.
    public static Level levelChange(int oldQuantity, int newQuantity) {
        if (oldQuantity > 0 && InventoryItem.isOutOfStock(newQuantity)) {
            return Level.OUT;
        }
        if (oldQuantity > InventoryItem.LOW_STOCK_THRESHOLD
                && InventoryItem.isLowStock(newQuantity)) {
            return Level.LOW;
        }
        return Level.NONE;
    }

    // Posts the notification and shows the in-app message.
    // Returns true if an alert was shown.
    public static boolean checkLevelChange(Context context, View anchor, String itemName,
                                           int oldQuantity, int newQuantity) {
        String message;

        switch (levelChange(oldQuantity, newQuantity)) {
            case OUT: {
                boolean notified = StockNotifier.sendZeroStockAlert(context, itemName);
                message = context.getString(notified
                        ? R.string.zero_stock_notified : R.string.zero_stock_in_app, itemName);
                break;
            }
            case LOW: {
                boolean notified = StockNotifier.sendLowStockAlert(context, itemName, newQuantity);
                message = context.getString(notified
                                ? R.string.low_stock_notified : R.string.low_stock_in_app,
                        itemName, newQuantity);
                break;
            }
            default:
                return false;
        }

        Snackbar.make(anchor, message, Snackbar.LENGTH_LONG).show();
        return true;
    }
}