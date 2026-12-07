package com.cs360.inventoryapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.cs360.inventoryapp.InventoryDatabaseHelper.UsersTable;

// Reads and writes user accounts in the users table
public class UserRepository {

    public enum CreateAccountResult {
        SUCCESS,
        USERNAME_TAKEN
    }

    private final InventoryDatabaseHelper dbHelper;

    public UserRepository(Context context) {
        dbHelper = InventoryDatabaseHelper.getInstance(context);
    }

    // Saves a new account with a hashed password. The UNIQUE constraint on
    // username makes the insert fail if the name already exists.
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

    // Returns true only if the username exists and the password matches its stored hash
    public boolean authenticate(String username, String password) {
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
}