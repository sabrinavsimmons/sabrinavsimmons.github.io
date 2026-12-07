package com.cs360.inventoryapp;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.text.Editable;
import android.text.TextWatcher;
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
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

// SMS Alerts screen: explains, requests, and shows the status of SMS permission
public class SmsAlertsActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "sms_alert_prefs";
    private static final String KEY_PERMISSION_REQUESTED = "sms_permission_requested";

    private MaterialCardView cardStatus;
    private TextView textStatusTitle;
    private TextView textStatusDetail;
    private MaterialButton buttonEnableSms;
    private TextInputLayout layoutPhone;
    private TextInputEditText editPhone;

    // Shows Android's system permission dialog and handles all three outcomes
    private final ActivityResultLauncher<String> requestSmsPermission =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                updateStatus();
                if (granted) {
                    showMessage(R.string.sms_granted_message);
                } else if (isPermanentlyDenied()) {
                    showSettingsMessage();
                } else {
                    showMessage(R.string.sms_denied_message);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_sms_alerts);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        MaterialToolbar toolbar = findViewById(R.id.toolbarSms);
        toolbar.setNavigationOnClickListener(v -> finish());

        cardStatus = findViewById(R.id.cardStatus);
        textStatusTitle = findViewById(R.id.textStatusTitle);
        textStatusDetail = findViewById(R.id.textStatusDetail);
        buttonEnableSms = findViewById(R.id.buttonEnableSms);
        layoutPhone = findViewById(R.id.layoutPhone);
        editPhone = findViewById(R.id.editPhone);
        MaterialButton buttonSendTest = findViewById(R.id.buttonSendTest);

        // Show the saved number, then save any changes as the user types,
        // so automated stock alerts know where to send
        editPhone.setText(SmsNotifier.getPhoneNumber(this));
        editPhone.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                layoutPhone.setError(null);
                SmsNotifier.savePhoneNumber(SmsAlertsActivity.this, s.toString().trim());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        buttonEnableSms.setOnClickListener(v -> enableAlerts());
        buttonSendTest.setOnClickListener(v -> sendTestAlert());
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh in case the user changed the permission in device settings
        updateStatus();
    }

    // True when the app has asked before, the user denied, and Android
    // will no longer show the dialog, so Settings is the only way to allow it
    private boolean isPermanentlyDenied() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        return !SmsNotifier.hasPermission(this)
                && prefs.getBoolean(KEY_PERMISSION_REQUESTED, false)
                && !shouldShowRequestPermissionRationale(Manifest.permission.SEND_SMS);
    }

    // Enable button: opens Settings if the dialog is blocked, otherwise asks for permission
    private void enableAlerts() {
        if (SmsNotifier.hasPermission(this)) {
            updateStatus();
        } else if (isPermanentlyDenied()) {
            openAppSettings();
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
        requestSmsPermission.launch(Manifest.permission.SEND_SMS);
    }

    // Updates the status card and button to match the current permission
    private void updateStatus() {
        boolean granted = SmsNotifier.hasPermission(this);
        boolean blocked = isPermanentlyDenied();

        if (granted) {
            textStatusTitle.setText(R.string.status_on_title);
            textStatusDetail.setText(R.string.status_on_detail);
            buttonEnableSms.setText(R.string.sms_enabled_button);
        } else if (blocked) {
            textStatusTitle.setText(R.string.status_off_title);
            textStatusDetail.setText(R.string.status_blocked_detail);
            buttonEnableSms.setText(R.string.open_settings_button);
        } else {
            textStatusTitle.setText(R.string.status_off_title);
            textStatusDetail.setText(R.string.status_off_detail);
            buttonEnableSms.setText(R.string.enable_sms_button);
        }

        cardStatus.setCardBackgroundColor(ContextCompat.getColor(this,
                granted ? R.color.brand_blue_container : R.color.surface_container));
        buttonEnableSms.setEnabled(!granted);
    }

    // Checks permission before every send, as the project requires
    private void sendTestAlert() {
        if (!SmsNotifier.hasPermission(this)) {
            if (isPermanentlyDenied()) {
                showSettingsMessage();
            } else {
                launchPermissionRequest();
            }
            return;
        }

        if (SmsNotifier.isSmsUnavailable(this)) {
            showMessage(R.string.sms_unavailable);
            return;
        }

        String phone = editPhone.getText() == null ? "" : editPhone.getText().toString().trim();
        if (phone.isEmpty()) {
            layoutPhone.setError(getString(R.string.phone_required));
            return;
        }

        boolean sent = SmsNotifier.sendSms(this, phone, getString(R.string.sms_test_message));
        showMessage(sent ? R.string.sms_test_sent : R.string.sms_send_failed);
    }

    private void showMessage(int messageId) {
        Snackbar.make(findViewById(R.id.main), messageId, Snackbar.LENGTH_LONG).show();
    }

    // Snackbar with a Settings button for when the dialog can no longer be shown
    private void showSettingsMessage() {
        Snackbar.make(findViewById(R.id.main), R.string.sms_denied_permanent, Snackbar.LENGTH_LONG)
                .setAction(R.string.open_settings, v -> openAppSettings())
                .show();
    }

    // Opens this app's page in device settings, where the user can allow SMS
    private void openAppSettings() {
        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.fromParts("package", getPackageName(), null));
        startActivity(intent);
    }
}