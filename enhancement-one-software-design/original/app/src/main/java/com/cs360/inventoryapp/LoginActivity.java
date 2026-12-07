package com.cs360.inventoryapp;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// Login screen: signs in existing users and creates accounts for new users
public class LoginActivity extends AppCompatActivity {

    private TextInputLayout layoutUsername;
    private TextInputLayout layoutPassword;
    private TextInputEditText editUsername;
    private TextInputEditText editPassword;
    private TextView textLoginError;
    private MaterialButton buttonLogin;
    private MaterialButton buttonCreateAccount;

    private UserRepository userRepository;

    // True while a login or account check is running, so repeated taps
    // or key presses cannot start a second request
    private boolean busy;

    // Password hashing is intentionally slow, so it runs on a background thread
    // and posts results back to the main thread to keep the screen responsive
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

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

        userRepository = new UserRepository(this);

        layoutUsername = findViewById(R.id.layoutUsername);
        layoutPassword = findViewById(R.id.layoutPassword);
        editUsername = findViewById(R.id.editUsername);
        editPassword = findViewById(R.id.editPassword);
        textLoginError = findViewById(R.id.textLoginError);
        buttonLogin = findViewById(R.id.buttonLogin);
        buttonCreateAccount = findViewById(R.id.buttonCreateAccount);

        // Keeps the show/hide password eye visible while an error is shown
        layoutPassword.setErrorIconDrawable(null);

        // Errors disappear as soon as the user starts typing
        clearErrorsOnInput(editUsername, layoutUsername);
        clearErrorsOnInput(editPassword, layoutPassword);

        // Pressing Done on the keyboard submits, completing the focus order
        editPassword.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                logIn();
                return true;
            }
            return false;
        });

        buttonLogin.setOnClickListener(v -> logIn());
        buttonCreateAccount.setOnClickListener(v -> createAccount());
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }

    // Checks the entered credentials against the users table
    private void logIn() {
        if (busy || hasMissingFields()) {
            return;
        }
        String username = getUsername();
        String password = getPassword();

        setBusy(true);
        executor.execute(() -> {
            boolean valid = userRepository.authenticate(username, password);
            mainHandler.post(() -> {
                setBusy(false);
                if (valid) {
                    openInventory();
                } else {
                    // The same message for a wrong username or password,
                    // so the screen does not reveal which accounts exist
                    textLoginError.setVisibility(View.VISIBLE);
                }
            });
        });
    }

    // Saves a new account to the users table if the password meets the policy
    // and the username is available
    private void createAccount() {
        if (busy || hasMissingFields()) {
            return;
        }
        String username = getUsername();
        String password = getPassword();

        PasswordPolicy.Result policyResult = PasswordPolicy.check(username, password);
        if (policyResult != PasswordPolicy.Result.ACCEPTABLE) {
            layoutPassword.setError(getString(policyMessage(policyResult)));
            editPassword.requestFocus();
            return;
        }

        setBusy(true);
        executor.execute(() -> {
            UserRepository.CreateAccountResult result =
                    userRepository.createAccount(username, password);
            mainHandler.post(() -> {
                setBusy(false);
                if (result == UserRepository.CreateAccountResult.SUCCESS) {
                    openInventory();
                } else {
                    layoutUsername.setError(getString(R.string.username_taken));
                    editUsername.requestFocus();
                }
            });
        });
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

    // Returns true if either field is empty, shows an error under each empty
    // one, and moves focus to the first field that needs attention
    private boolean hasMissingFields() {
        boolean usernameMissing = getUsername().isEmpty();
        boolean passwordMissing = getPassword().isEmpty();

        layoutUsername.setError(usernameMissing ? getString(R.string.username_required) : null);
        layoutPassword.setError(passwordMissing ? getString(R.string.password_required) : null);

        if (usernameMissing) {
            editUsername.requestFocus();
        } else if (passwordMissing) {
            editPassword.requestFocus();
        }
        return usernameMissing || passwordMissing;
    }

    // Usernames are trimmed; passwords are used exactly as typed
    private String getUsername() {
        return editUsername.getText() == null ? "" : editUsername.getText().toString().trim();
    }

    private String getPassword() {
        return editPassword.getText() == null ? "" : editPassword.getText().toString();
    }

    // Prevents double submissions while an account check is running
    private void setBusy(boolean isBusy) {
        busy = isBusy;
        buttonLogin.setEnabled(!isBusy);
        buttonCreateAccount.setEnabled(!isBusy);
    }

    private void clearErrorsOnInput(TextInputEditText field, TextInputLayout layout) {
        field.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                layout.setError(null);
                textLoginError.setVisibility(View.GONE);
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