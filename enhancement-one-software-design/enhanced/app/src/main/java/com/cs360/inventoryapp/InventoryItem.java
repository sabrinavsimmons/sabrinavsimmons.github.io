package com.cs360.inventoryapp;

// One row from the items table, read as an unchangeable snapshot.
// To change an item, update the database, then load the item again.
public class InventoryItem {

    // Quantities from 1 up to this value are considered low stock
    public static final int LOW_STOCK_THRESHOLD = 5;

    private final long id;
    private final String name;
    private final int quantity;

    public InventoryItem(long id, String name, int quantity) {
        this.id = id;
        this.name = name;
        this.quantity = quantity;
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getQuantity() {
        return quantity;
    }

    public static boolean isOutOfStock(int quantity) {
        return quantity == 0;
    }

    public static boolean isLowStock(int quantity) {
        return quantity > 0 && quantity <= LOW_STOCK_THRESHOLD;
    }
}