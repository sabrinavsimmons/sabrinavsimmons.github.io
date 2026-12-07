package com.cs360.inventoryapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

// Login screen: displays the state from LoginViewModel and passes user actions
// to it. All validation, threading, and account logic now lives in the
// ViewModel, so this class only handles what appears on screen.
public class LoginActivity extends AppCompatActivity {

    private TextInputLayout layoutUsername;
    private TextInputLayout layoutPassword;
    private TextInputEditText editUsername;
    private TextInputEditText editPassword;
    private TextView textLoginError;
    private MaterialButton buttonLogin;
    private MaterialButton buttonCreateAccount;

    private LoginViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        layoutUsername = findViewById(R.id.layoutUsername);
        layoutPassword = findViewById(R.id.layoutPassword);
        editUsername = findViewById(R.id.editUsername);
        editPassword = findViewById(R.id.editPassword);
        textLoginError = findViewById(R.id.textLoginError);
        buttonLogin = findViewById(R.id.buttonLogin);
        buttonCreateAccount = findViewById(R.id.buttonCreateAccount);

        // Keeps the show/hide password eye visible while an error is shown
        layoutPassword.setErrorIconDrawable(null);

        // Android keeps the same ViewModel when the screen rotates, so a
        // login that is already running is not lost
        viewModel = new ViewModelProvider(this, LoginViewModel.factory(this))
                .get(LoginViewModel.class);
        viewModel.getState().observe(this, this::render);

        // Pressing Done on the keyboard submits, completing the focus order
        editPassword.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                viewModel.logIn(textOf(editUsername), textOf(editPassword));
                return true;
            }
            return false;
        });

        buttonLogin.setOnClickListener(v ->
                viewModel.logIn(textOf(editUsername), textOf(editPassword)));
        buttonCreateAccount.setOnClickListener(v ->
                viewModel.createAccount(textOf(editUsername), textOf(editPassword)));
    }

    @Override
    protected void onPostCreate(@Nullable Bundle savedInstanceState) {
        super.onPostCreate(savedInstanceState);
        // Added after Android restores the typed text on rotation, so restoring
        // the text does not count as the user editing it and erase the errors
        clearMessagesOnInput(editUsername);
        clearMessagesOnInput(editPassword);
    }

    // Updates the screen to match the ViewModel's current state
    private void render(LoginViewModel.State state) {
        boolean working = state.status == LoginViewModel.Status.WORKING;
        buttonLogin.setEnabled(!working);
        buttonCreateAccount.setEnabled(!working);

        if (working) {
            return;
        }

        layoutUsername.setError(null);
        layoutPassword.setError(null);
        textLoginError.setVisibility(View.GONE);

        switch (state.status) {
            case MISSING_FIELDS:
                if (state.usernameMissing) {
                    layoutUsername.setError(getString(R.string.username_required));
                }
                if (state.passwordMissing) {
                    layoutPassword.setError(getString(R.string.password_required));
                }
                (state.usernameMissing ? editUsername : editPassword).requestFocus();
                break;
            case WEAK_PASSWORD:
                layoutPassword.setError(getString(policyMessage(state.policyResult)));
                editPassword.requestFocus();
                break;
            case USERNAME_TAKEN:
                layoutUsername.setError(getString(R.string.username_taken));
                editUsername.requestFocus();
                break;
            case INVALID_CREDENTIALS:
                showLoginError(R.string.login_error);
                break;
            case LOCKED:
                showLoginError(R.string.account_locked);
                break;
            case SUCCESS:
                openInventory();
                break;
            default:
                // IDLE: nothing to show
                break;
        }
    }

    private void showLoginError(int messageRes) {
        textLoginError.setText(messageRes);
        textLoginError.setVisibility(View.VISIBLE);
    }

    // Explains which password rule was not met
    private int policyMessage(PasswordPolicy.Result result) {
        switch (result) {
            case TOO_SHORT:
                return R.string.password_too_short;
            case TOO_COMMON:
                return R.string.password_too_common;
            default:
                return R.string.password_too_predictable;
        }
    }

    private static String textOf(TextInputEditText field) {
        return field.getText() == null ? "" : field.getText().toString();
    }

    // Errors disappear as soon as the user starts typing
    private void clearMessagesOnInput(TextInputEditText field) {
        field.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                viewModel.clearMessages();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    // Opens the grid and closes Login so Back does not return to it
    private void openInventory() {
        startActivity(new Intent(this, InventoryActivity.class));
        finish();
    }
}