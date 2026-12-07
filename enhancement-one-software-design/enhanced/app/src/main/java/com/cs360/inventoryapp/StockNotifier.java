package com.cs360.inventoryapp;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

// Sends stock alerts as notifications on this device. Unlike SMS, this needs
// no phone number, never sends data off the device, and cannot cost money.
public final class StockNotifier {

    private static final String CHANNEL_ID = "stock_alerts";

    private StockNotifier() {
        // Utility class; not meant to be instantiated
    }

    // Android 13 and higher require the user's permission to post notifications.
    // On every version, the user can also turn notifications off in Settings.
    public static boolean hasPermission(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            return false;
        }
        return NotificationManagerCompat.from(context).areNotificationsEnabled();
    }

    // Creates the "Stock alerts" category users see in Settings; safe to call more than once
    public static void createChannel(Context context) {
        NotificationChannel channel = new NotificationChannel(CHANNEL_ID,
                context.getString(R.string.channel_name), NotificationManager.IMPORTANCE_DEFAULT);
        channel.setDescription(context.getString(R.string.channel_description));
        context.getSystemService(NotificationManager.class).createNotificationChannel(channel);
    }

    // Automated alert when an item reaches zero
    public static boolean sendZeroStockAlert(Context context, String itemName) {
        return post(context, itemName, context.getString(R.string.notify_zero_stock, itemName));
    }

    // Automated alert when an item drops into the low-stock range
    public static boolean sendLowStockAlert(Context context, String itemName, int quantity) {
        return post(context, itemName,
                context.getString(R.string.notify_low_stock, itemName, quantity));
    }

    // Lets the user confirm that notifications work
    public static boolean sendTestAlert(Context context) {
        return post(context, "test", context.getString(R.string.notify_test));
    }

    // Checks permission before posting and posts nothing without it,
    // so the app keeps working with in-app messages only
    @SuppressLint("MissingPermission")
    private static boolean post(Context context, String key, String message) {
        if (!hasPermission(context)) {
            return false;
        }
        createChannel(context);

        // Tapping the alert opens the login screen, so stock data stays behind authentication
        Intent intent = new Intent(context, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        PendingIntent openApp = PendingIntent.getActivity(
                context, 0, intent, PendingIntent.FLAG_IMMUTABLE);

        // On a locked screen, only this generic version is shown, so item names stay private
        NotificationCompat.Builder lockScreenVersion =
                new NotificationCompat.Builder(context, CHANNEL_ID)
                        .setSmallIcon(R.drawable.ic_notifications)
                        .setContentTitle(context.getString(R.string.notify_title))
                        .setContentText(context.getString(R.string.notify_public_text));

        NotificationCompat.Builder alert = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notifications)
                .setContentTitle(context.getString(R.string.notify_title))
                .setContentText(message)
                .setContentIntent(openApp)
                .setAutoCancel(true)
                .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
                .setPublicVersion(lockScreenVersion.build());

        try {
            // One notification per item, so a new alert replaces that item's older one
            NotificationManagerCompat.from(context).notify(key.hashCode(), alert.build());
            return true;
        } catch (SecurityException e) {
            // Permission was revoked between the check and the post
            return false;
        }
    }
}