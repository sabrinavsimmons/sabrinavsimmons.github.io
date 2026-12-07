package com.cs360.inventoryapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.cs360.inventoryapp.InventoryDatabaseHelper.LoginAttemptsTable;
import com.cs360.inventoryapp.InventoryDatabaseHelper.UsersTable;

// Reads and writes user accounts in the users table, and tracks failed
// logins in the login_attempts table to stop password guessing
public class UserRepository implements LoginViewModel.Accounts {

    public enum CreateAccountResult {
        SUCCESS,
        USERNAME_TAKEN
    }

    public enum AuthResult {
        SUCCESS,
        INVALID_CREDENTIALS,
        LOCKED
    }

    private final InventoryDatabaseHelper dbHelper;

    public UserRepository(Context context) {
        dbHelper = InventoryDatabaseHelper.getInstance(context);
    }

    // Saves a new account with a hashed password. The UNIQUE constraint on
    // username makes the insert fail if the name already exists.
    @Override
    public CreateAccountResult createAccount(String username, String password) {
        PasswordHasher.HashedPassword hashed = PasswordHasher.hashNewPassword(password);

        ContentValues values = new ContentValues();
        values.put(UsersTable.COLUMN_USERNAME, username);
        values.put(UsersTable.COLUMN_PASSWORD_HASH, hashed.hash);
        values.put(UsersTable.COLUMN_SALT, hashed.salt);

        long rowId = dbHelper.getWritableDatabase().insertWithOnConflict(
                UsersTable.TABLE_NAME, null, values, SQLiteDatabase.CONFLICT_IGNORE);

        return rowId == -1 ? CreateAccountResult.USERNAME_TAKEN : CreateAccountResult.SUCCESS;
    }

    // Checks a username and password, refusing to check at all while the
    // username is locked, and locking it after too many failures in a row
    @Override
    public AuthResult authenticate(String username, String password) {
        long now = System.currentTimeMillis();
        LockoutPolicy.Attempts attempts = loadAttempts(username);

        // A locked username is refused before the password is even checked
        if (LockoutPolicy.isLocked(attempts, now)) {
            return AuthResult.LOCKED;
        }

        if (passwordMatches(username, password)) {
            clearAttempts(username);
            return AuthResult.SUCCESS;
        }

        LockoutPolicy.Attempts updated = LockoutPolicy.afterFailure(attempts, now);
        saveAttempts(username, updated);
        return LockoutPolicy.isLocked(updated, now)
                ? AuthResult.LOCKED
                : AuthResult.INVALID_CREDENTIALS;
    }

    // Returns true only if the username exists and the password matches its stored hash
    private boolean passwordMatches(String username, String password) {
        // Parameterized query: user input is never inserted into the SQL text,
        // which prevents SQL injection
        try (Cursor cursor = dbHelper.getReadableDatabase().query(
                UsersTable.TABLE_NAME,
                new String[]{UsersTable.COLUMN_PASSWORD_HASH, UsersTable.COLUMN_SALT},
                UsersTable.COLUMN_USERNAME + " = ?",
                new String[]{username},
                null, null, null)) {

            if (!cursor.moveToFirst()) {
                return false;
            }

            String storedHash = cursor.getString(0);
            String storedSalt = cursor.getString(1);
            return PasswordHasher.verify(password, storedHash, storedSalt);
        }
    }

    private LockoutPolicy.Attempts loadAttempts(String username) {
        try (Cursor cursor = dbHelper.getReadableDatabase().query(
                LoginAttemptsTable.TABLE_NAME,
                new String[]{LoginAttemptsTable.COLUMN_FAILED_COUNT,
                        LoginAttemptsTable.COLUMN_LOCKED_UNTIL},
                LoginAttemptsTable.COLUMN_USERNAME + " = ?",
                new String[]{username},
                null, null, null)) {

            if (!cursor.moveToFirst()) {
                return LockoutPolicy.NONE;
            }
            return new LockoutPolicy.Attempts(cursor.getInt(0), cursor.getLong(1));
        }
    }

    private void saveAttempts(String username, LockoutPolicy.Attempts attempts) {
        ContentValues values = new ContentValues();
        values.put(LoginAttemptsTable.COLUMN_USERNAME, username);
        values.put(LoginAttemptsTable.COLUMN_FAILED_COUNT, attempts.failedCount);
        values.put(LoginAttemptsTable.COLUMN_LOCKED_UNTIL, attempts.lockedUntil);
        dbHelper.getWritableDatabase().insertWithOnConflict(
                LoginAttemptsTable.TABLE_NAME, null, values, SQLiteDatabase.CONFLICT_REPLACE);
    }

    // A successful login resets the count
    private void clearAttempts(String username) {
        dbHelper.getWritableDatabase().delete(
                LoginAttemptsTable.TABLE_NAME,
                LoginAttemptsTable.COLUMN_USERNAME + " = ?",
                new String[]{username});
    }
}