package com.cs360.inventoryapp;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.snackbar.Snackbar;

// Stock Alerts screen: explains, requests, and shows the status of
// notification permission. Replaces the SMS screen, so the app no longer
// needs SEND_SMS or a phone number.
public class StockAlertsActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "alert_prefs";
    private static final String KEY_PERMISSION_REQUESTED = "notification_permission_requested";

    private MaterialCardView cardStatus;
    private TextView textStatusTitle;
    private TextView textStatusDetail;
    private MaterialButton buttonEnableAlerts;

    // Shows Android's system permission dialog and handles all three outcomes
    private final ActivityResultLauncher<String> requestNotificationPermission =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                updateStatus();
                if (StockNotifier.hasPermission(this)) {
                    showMessage(R.string.alerts_granted_message);
                } else if (isBlocked()) {
                    showSettingsMessage();
                } else {
                    showMessage(R.string.alerts_denied_message);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_stock_alerts);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        MaterialToolbar toolbar = findViewById(R.id.toolbarAlerts);
        toolbar.setNavigationOnClickListener(v -> finish());

        cardStatus = findViewById(R.id.cardStatus);
        textStatusTitle = findViewById(R.id.textStatusTitle);
        textStatusDetail = findViewById(R.id.textStatusDetail);
        buttonEnableAlerts = findViewById(R.id.buttonEnableAlerts);
        MaterialButton buttonSendTest = findViewById(R.id.buttonSendTest);

        // Register the "Stock alerts" category so it appears in device settings
        StockNotifier.createChannel(this);

        buttonEnableAlerts.setOnClickListener(v -> enableAlerts());
        buttonSendTest.setOnClickListener(v -> sendTestAlert());
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh in case the user changed notifications in device settings
        updateStatus();
    }

    // Android 13 and higher ask with a system dialog; older versions do not
    private static boolean usesPermissionDialog() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU;
    }

    private boolean dialogPermissionGranted() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                == PackageManager.PERMISSION_GRANTED;
    }

    // True when only device Settings can turn alerts on: notifications were
    // switched off there, or the user denied the dialog and Android will no
    // longer show it
    private boolean isBlocked() {
        if (StockNotifier.hasPermission(this)) {
            return false;
        }
        if (!usesPermissionDialog() || dialogPermissionGranted()) {
            return true;
        }
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        return prefs.getBoolean(KEY_PERMISSION_REQUESTED, false)
                && !shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS);
    }

    // Enable button: opens Settings if blocked, otherwise asks for permission
    private void enableAlerts() {
        if (StockNotifier.hasPermission(this)) {
            updateStatus();
        } else if (isBlocked()) {
            openNotificationSettings();
        } else {
            launchPermissionRequest();
        }
    }

    // Records that the app has asked, then shows the system dialog
    private void launchPermissionRequest() {
        getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_PERMISSION_REQUESTED, true)
                .apply();
        requestNotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS);
    }

    // Updates the status card and button to match the current permission
    private void updateStatus() {
        boolean enabled = StockNotifier.hasPermission(this);
        boolean blocked = isBlocked();

        if (enabled) {
            textStatusTitle.setText(R.string.status_on_title);
            textStatusDetail.setText(R.string.status_on_detail);
            buttonEnableAlerts.setText(R.string.alerts_enabled_button);
        } else if (blocked) {
            textStatusTitle.setText(R.string.status_off_title);
            textStatusDetail.setText(R.string.status_blocked_detail);
            buttonEnableAlerts.setText(R.string.open_settings_button);
        } else {
            textStatusTitle.setText(R.string.status_off_title);
            textStatusDetail.setText(R.string.status_off_detail);
            buttonEnableAlerts.setText(R.string.enable_alerts_button);
        }

        cardStatus.setCardBackgroundColor(ContextCompat.getColor(this,
                enabled ? R.color.brand_blue_container : R.color.surface_container));
        buttonEnableAlerts.setEnabled(!enabled);
    }

    // Checks permission before every test, the same way automated alerts do
    private void sendTestAlert() {
        if (!StockNotifier.hasPermission(this)) {
            if (isBlocked()) {
                showSettingsMessage();
            } else {
                launchPermissionRequest();
            }
            return;
        }

        boolean sent = StockNotifier.sendTestAlert(this);
        showMessage(sent ? R.string.test_alert_sent : R.string.test_alert_failed);
    }

    private void showMessage(int messageId) {
        Snackbar.make(findViewById(R.id.main), messageId, Snackbar.LENGTH_LONG).show();
    }

    // Snackbar with a Settings button for when only Settings can enable alerts
    private void showSettingsMessage() {
        Snackbar.make(findViewById(R.id.main), R.string.alerts_denied_permanent,
                        Snackbar.LENGTH_LONG)
                .setAction(R.string.open_settings, v -> openNotificationSettings())
                .show();
    }

    // Opens this app's notification page in device settings
    private void openNotificationSettings() {
        Intent intent = new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                .putExtra(Settings.EXTRA_APP_PACKAGE, getPackageName());
        startActivity(intent);
    }
}