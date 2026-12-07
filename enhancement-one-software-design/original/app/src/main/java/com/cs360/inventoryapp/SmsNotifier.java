package com.cs360.inventoryapp;

import android.Manifest;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.telephony.SmsManager;

import androidx.core.content.ContextCompat;

// Shared SMS logic used by the SMS Alerts screen and the inventory grid
public final class SmsNotifier {

    private static final String PREFS_NAME = "sms_alert_prefs";
    private static final String KEY_PHONE = "sms_phone_number";

    private SmsNotifier() {
        // Utility class; not meant to be instantiated
    }

    public static void savePhoneNumber(Context context, String phone) {
        prefs(context).edit().putString(KEY_PHONE, phone).apply();
    }

    public static String getPhoneNumber(Context context) {
        return prefs(context).getString(KEY_PHONE, "");
    }

    // Checks whether the user has granted SEND_SMS
    public static boolean hasPermission(Context context) {
        return ContextCompat.checkSelfPermission(context, Manifest.permission.SEND_SMS)
                == PackageManager.PERMISSION_GRANTED;
    }

    // True on devices without telephony, such as some tablets
    public static boolean isSmsUnavailable(Context context) {
        return !context.getPackageManager().hasSystemFeature(PackageManager.FEATURE_TELEPHONY);
    }

    // Sends one text message; returns false if sending failed
    public static boolean sendSms(Context context, String phone, String message) {
        try {
            getSmsManager(context).sendTextMessage(phone, null, message, null, null);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    // Automated alert when an item reaches zero
    public static boolean sendZeroStockAlert(Context context, String itemName) {
        return sendAlert(context,
                context.getString(R.string.sms_zero_stock_message, itemName));
    }

    // Automated alert when an item drops into the low-stock range
    public static boolean sendLowStockAlert(Context context, String itemName, int quantity) {
        return sendAlert(context,
                context.getString(R.string.sms_low_stock_message, itemName, quantity));
    }

    // Checks permission before sending and sends nothing if permission was
    // denied or no phone number is saved, so the app keeps working without notifications
    private static boolean sendAlert(Context context, String message) {
        if (!hasPermission(context) || isSmsUnavailable(context)) {
            return false;
        }

        String phone = getPhoneNumber(context);
        if (phone.isEmpty()) {
            return false;
        }

        return sendSms(context, phone, message);
    }

    // Uses the current SmsManager API on Android 12+ and the older one below it
    @SuppressWarnings("deprecation")
    private static SmsManager getSmsManager(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            return context.getSystemService(SmsManager.class);
        }
        return SmsManager.getDefault();
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }
}