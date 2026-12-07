package com.cs360.inventoryapp;

import android.content.Context;
import android.view.View;

import com.google.android.material.snackbar.Snackbar;

// Decides when a quantity change should trigger a stock alert, sends the
// SMS when permitted, and always shows an in-app message
public final class StockAlerts {

    // Used as the "previous quantity" for a brand-new item, so a new item
    // that starts low or at zero triggers its alert immediately
    public static final int NEW_ITEM = Integer.MAX_VALUE;

    private StockAlerts() {
        // Utility class; not meant to be instantiated
    }

    // Alerts only when stock crosses a level going down, never on restocking
    // or for an item that was already at that level. Returns true if an alert was shown.
    public static boolean checkLevelChange(Context context, View anchor, String itemName,
                                           int oldQuantity, int newQuantity) {
        String message;

        if (oldQuantity > 0 && InventoryItem.isOutOfStock(newQuantity)) {
            boolean smsSent = SmsNotifier.sendZeroStockAlert(context, itemName);
            message = context.getString(smsSent
                    ? R.string.zero_stock_sms_sent : R.string.zero_stock_in_app, itemName);
        } else if (oldQuantity > InventoryItem.LOW_STOCK_THRESHOLD
                && InventoryItem.isLowStock(newQuantity)) {
            boolean smsSent = SmsNotifier.sendLowStockAlert(context, itemName, newQuantity);
            message = context.getString(smsSent
                            ? R.string.low_stock_sms_sent : R.string.low_stock_in_app,
                    itemName, newQuantity);
        } else {
            return false;
        }

        Snackbar.make(anchor, message, Snackbar.LENGTH_LONG).show();
        return true;
    }
}