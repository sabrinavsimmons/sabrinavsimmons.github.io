package com.cs360.inventoryapp;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

// Creates and upgrades the app's SQLite database, which stores user accounts
// and inventory items so no data is lost when the app closes
public final class InventoryDatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "inventory.db";
    private static final int DATABASE_VERSION = 2;

    private static InventoryDatabaseHelper instance;

    // Column names for the users table
    public static final class UsersTable {
        public static final String TABLE_NAME = "users";
        public static final String COLUMN_ID = "_id";
        public static final String COLUMN_USERNAME = "username";
        public static final String COLUMN_PASSWORD_HASH = "password_hash";
        public static final String COLUMN_SALT = "salt";

        private UsersTable() {
            // Holds constants only
        }
    }

    // Column names for the items table
    public static final class ItemsTable {
        public static final String TABLE_NAME = "items";
        public static final String COLUMN_ID = "_id";
        public static final String COLUMN_NAME = "name";
        public static final String COLUMN_QUANTITY = "quantity";

        private ItemsTable() {
            // Holds constants only
        }
    }

    // Column names for the login_attempts table, added in database version 2.
    // Failures are tracked by the username typed, whether or not that account
    // exists, so a lockout never reveals which usernames are real.
    public static final class LoginAttemptsTable {
        public static final String TABLE_NAME = "login_attempts";
        public static final String COLUMN_USERNAME = "username";
        public static final String COLUMN_FAILED_COUNT = "failed_count";
        public static final String COLUMN_LOCKED_UNTIL = "locked_until";

        private LoginAttemptsTable() {
            // Holds constants only
        }
    }

    // Usernames are unique regardless of capitalization, and passwords are
    // stored only as a salted hash, never as plain text
    private static final String CREATE_USERS_TABLE =
            "CREATE TABLE " + UsersTable.TABLE_NAME + " ("
                    + UsersTable.COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + UsersTable.COLUMN_USERNAME + " TEXT NOT NULL UNIQUE COLLATE NOCASE, "
                    + UsersTable.COLUMN_PASSWORD_HASH + " TEXT NOT NULL, "
                    + UsersTable.COLUMN_SALT + " TEXT NOT NULL)";

    // Quantity can never be negative, enforced by the database itself
    private static final String CREATE_ITEMS_TABLE =
            "CREATE TABLE " + ItemsTable.TABLE_NAME + " ("
                    + ItemsTable.COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + ItemsTable.COLUMN_NAME + " TEXT NOT NULL, "
                    + ItemsTable.COLUMN_QUANTITY + " INTEGER NOT NULL CHECK ("
                    + ItemsTable.COLUMN_QUANTITY + " >= 0))";

    // One row per username that has failed to log in; matches usernames
    // regardless of capitalization, the same way the users table does
    private static final String CREATE_LOGIN_ATTEMPTS_TABLE =
            "CREATE TABLE IF NOT EXISTS " + LoginAttemptsTable.TABLE_NAME + " ("
                    + LoginAttemptsTable.COLUMN_USERNAME + " TEXT PRIMARY KEY COLLATE NOCASE, "
                    + LoginAttemptsTable.COLUMN_FAILED_COUNT + " INTEGER NOT NULL DEFAULT 0, "
                    + LoginAttemptsTable.COLUMN_LOCKED_UNTIL + " INTEGER NOT NULL DEFAULT 0)";

    // One shared instance prevents multiple open connections to the same database
    public static synchronized InventoryDatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new InventoryDatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private InventoryDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    // Runs once, the first time the app opens the database
    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_USERS_TABLE);
        db.execSQL(CREATE_ITEMS_TABLE);
        db.execSQL(CREATE_LOGIN_ATTEMPTS_TABLE);
    }

    // Upgrades the schema step by step without deleting data. The original
    // version dropped every table here, which would have erased all accounts
    // and inventory the first time the schema changed.
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL(CREATE_LOGIN_ATTEMPTS_TABLE);
        }
    }
}