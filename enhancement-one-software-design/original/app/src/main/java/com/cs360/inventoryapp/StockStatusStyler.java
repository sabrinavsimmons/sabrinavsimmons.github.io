package com.cs360.inventoryapp;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.View;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

// Applies the same three-level stock styling everywhere:
// normal (no label), low stock (amber), and out of stock (red)
public final class StockStatusStyler {

    private StockStatusStyler() {
        // Utility class; not meant to be instantiated
    }

    public static void apply(Context context, TextView statusLabel, TextView quantityText,
                             int quantity, int normalQuantityColorRes) {
        if (InventoryItem.isOutOfStock(quantity)) {
            showLabel(context, statusLabel, R.string.out_of_stock,
                    R.color.error_red, R.color.error_container);
            quantityText.setTextColor(ContextCompat.getColor(context, R.color.error_red));
        } else if (InventoryItem.isLowStock(quantity)) {
            showLabel(context, statusLabel, R.string.low_stock,
                    R.color.amber_text, R.color.amber_container);
            quantityText.setTextColor(ContextCompat.getColor(context, R.color.amber_text));
        } else {
            statusLabel.setVisibility(View.GONE);
            quantityText.setTextColor(ContextCompat.getColor(context, normalQuantityColorRes));
        }
    }

    private static void showLabel(Context context, TextView label, int textRes,
                                  int textColorRes, int backgroundColorRes) {
        label.setText(textRes);
        label.setTextColor(ContextCompat.getColor(context, textColorRes));
        label.setBackgroundTintList(ColorStateList.valueOf(
                ContextCompat.getColor(context, backgroundColorRes)));
        label.setVisibility(View.VISIBLE);
    }
}