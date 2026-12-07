package com.cs360.inventoryapp;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

// Item Details screen: loads one item from the database, saves each quantity
// change immediately, and can permanently remove the item
public class ItemDetailActivity extends AppCompatActivity {

    private ItemRepository itemRepository;
    private TextView textQuantity;
    private TextView textStockStatus;
    private View rootView;

    private long itemId;
    private String itemName;
    private int quantity;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_item_detail);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        itemRepository = new ItemRepository(this);
        rootView = findViewById(R.id.main);

        // Loads the current values from the database by ID, so the screen is
        // always accurate, including after rotation
        itemId = getIntent().getLongExtra(InventoryActivity.EXTRA_ITEM_ID, -1);
        InventoryItem item = itemRepository.getItem(itemId);
        if (item == null) {
            finish();
            return;
        }
        itemName = item.getName();
        quantity = item.getQuantity();

        MaterialToolbar toolbar = findViewById(R.id.toolbarItemDetail);
        TextView textName = findViewById(R.id.textDetailItemName);
        textQuantity = findViewById(R.id.textDetailQuantity);
        textStockStatus = findViewById(R.id.textDetailStockStatus);
        MaterialButton buttonIncrease = findViewById(R.id.buttonIncrease);
        MaterialButton buttonDecrease = findViewById(R.id.buttonDecrease);
        MaterialButton buttonRemove = findViewById(R.id.buttonRemoveItem);

        textName.setText(itemName);
        showQuantity();

        toolbar.setNavigationOnClickListener(v -> finish());
        buttonIncrease.setOnClickListener(v -> changeQuantity(quantity + 1));
        buttonDecrease.setOnClickListener(v -> {
            if (quantity > 0) {
                changeQuantity(quantity - 1);
            }
        });
        buttonRemove.setOnClickListener(v -> confirmRemove());
    }

    // Update: saves the new quantity, refreshes the display, and checks
    // whether the change crossed a stock alert level
    private void changeQuantity(int newQuantity) {
        if (!itemRepository.updateQuantity(itemId, newQuantity)) {
            return;
        }
        int oldQuantity = quantity;
        quantity = newQuantity;
        showQuantity();
        StockAlerts.checkLevelChange(this, rootView, itemName, oldQuantity, newQuantity);
    }

    // Delete: asks for confirmation, then removes the item and returns to the grid
    private void confirmRemove() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.confirm_delete_title)
                .setMessage(getString(R.string.confirm_delete_message, itemName))
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    itemRepository.deleteItem(itemId);
                    finish();
                })
                .show();
    }

    // Displays the quantity with normal, low (amber), or out of stock (red) styling
    private void showQuantity() {
        textQuantity.setText(String.valueOf(quantity));
        StockStatusStyler.apply(this, textStockStatus, textQuantity, quantity, R.color.brand_blue);
    }
}