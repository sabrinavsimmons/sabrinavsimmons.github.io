package com.cs360.inventoryapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;

import com.cs360.inventoryapp.InventoryDatabaseHelper.ItemsTable;

import java.util.ArrayList;
import java.util.List;

// Reads and writes inventory items in the items table (create, read, update, delete)
public class ItemRepository implements InventoryViewModel.Items {

    private static final String[] ITEM_COLUMNS = {
            ItemsTable.COLUMN_ID, ItemsTable.COLUMN_NAME, ItemsTable.COLUMN_QUANTITY
    };
    private static final String WHERE_ID = ItemsTable.COLUMN_ID + " = ?";

    private final InventoryDatabaseHelper dbHelper;

    public ItemRepository(Context context) {
        dbHelper = InventoryDatabaseHelper.getInstance(context);
    }

    // Read: every item, sorted alphabetically for easy scanning
    @Override
    public List<InventoryItem> getAllItems() {
        List<InventoryItem> items = new ArrayList<>();
        try (Cursor cursor = dbHelper.getReadableDatabase().query(
                ItemsTable.TABLE_NAME, ITEM_COLUMNS, null, null, null, null,
                ItemsTable.COLUMN_NAME + " COLLATE NOCASE")) {
            while (cursor.moveToNext()) {
                items.add(fromCursor(cursor));
            }
        }
        return items;
    }

    // Read: one item by ID, or null if it no longer exists
    public InventoryItem getItem(long id) {
        try (Cursor cursor = dbHelper.getReadableDatabase().query(
                ItemsTable.TABLE_NAME, ITEM_COLUMNS, WHERE_ID,
                new String[]{String.valueOf(id)}, null, null, null)) {
            return cursor.moveToFirst() ? fromCursor(cursor) : null;
        }
    }

    // Checks for an existing item with the same name, ignoring capitalization
    public boolean itemNameExists(String name) {
        try (Cursor cursor = dbHelper.getReadableDatabase().query(
                ItemsTable.TABLE_NAME, new String[]{ItemsTable.COLUMN_ID},
                ItemsTable.COLUMN_NAME + " = ? COLLATE NOCASE",
                new String[]{name}, null, null, null)) {
            return cursor.moveToFirst();
        }
    }

    // Create: returns the new item's ID, or -1 if the insert failed
    public long addItem(String name, int quantity) {
        ContentValues values = new ContentValues();
        values.put(ItemsTable.COLUMN_NAME, name);
        values.put(ItemsTable.COLUMN_QUANTITY, quantity);
        return dbHelper.getWritableDatabase().insert(ItemsTable.TABLE_NAME, null, values);
    }

    // Update: returns true if exactly one item was changed
    public boolean updateQuantity(long id, int quantity) {
        ContentValues values = new ContentValues();
        values.put(ItemsTable.COLUMN_QUANTITY, quantity);
        int rows = dbHelper.getWritableDatabase().update(
                ItemsTable.TABLE_NAME, values, WHERE_ID, new String[]{String.valueOf(id)});
        return rows == 1;
    }

    // Delete: returns true if exactly one item was removed
   @Override
    public boolean deleteItem(long id) {
        int rows = dbHelper.getWritableDatabase().delete(
                ItemsTable.TABLE_NAME, WHERE_ID, new String[]{String.valueOf(id)});
        return rows == 1;
    }

    // Column order matches ITEM_COLUMNS
    private InventoryItem fromCursor(Cursor cursor) {
        return new InventoryItem(cursor.getLong(0), cursor.getString(1), cursor.getInt(2));
    }
}