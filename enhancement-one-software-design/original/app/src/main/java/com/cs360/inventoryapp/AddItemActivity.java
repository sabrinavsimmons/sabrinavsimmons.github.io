package com.cs360.inventoryapp;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

// Add Item screen: validates a new item's name and starting quantity and
// saves it to the database
public class AddItemActivity extends AppCompatActivity {

    private TextInputLayout layoutItemName;
    private TextInputLayout layoutQuantity;
    private TextInputEditText editItemName;
    private TextInputEditText editQuantity;

    private ItemRepository itemRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_item);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        itemRepository = new ItemRepository(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbarAddItem);
        MaterialButton buttonSave = findViewById(R.id.buttonSaveItem);
        MaterialButton buttonCancel = findViewById(R.id.buttonCancel);
        layoutItemName = findViewById(R.id.layoutItemName);
        layoutQuantity = findViewById(R.id.layoutQuantity);
        editItemName = findViewById(R.id.editItemName);
        editQuantity = findViewById(R.id.editQuantity);

        // Back arrow and Cancel return to the grid without adding anything
        toolbar.setNavigationOnClickListener(v -> finish());
        buttonCancel.setOnClickListener(v -> finish());

        buttonSave.setOnClickListener(v -> saveItem());
    }

    // Create: validates both fields, rejects duplicate names, then inserts the
    // item and returns its database ID to the grid
    private void saveItem() {
        String name = editItemName.getText() == null
                ? "" : editItemName.getText().toString().trim();
        String quantityText = editQuantity.getText() == null
                ? "" : editQuantity.getText().toString().trim();

        boolean valid = true;

        if (name.isEmpty()) {
            layoutItemName.setError(getString(R.string.item_name_required));
            valid = false;
        } else if (itemRepository.itemNameExists(name)) {
            layoutItemName.setError(getString(R.string.item_name_exists));
            valid = false;
        } else {
            layoutItemName.setError(null);
        }

        if (quantityText.isEmpty()) {
            layoutQuantity.setError(getString(R.string.quantity_required));
            valid = false;
        } else {
            layoutQuantity.setError(null);
        }

        if (!valid) {
            return;
        }

        // inputType="number" and maxLength="6" guarantee a valid whole number here
        int quantity = Integer.parseInt(quantityText);
        long newItemId = itemRepository.addItem(name, quantity);

        if (newItemId == -1) {
            Snackbar.make(findViewById(R.id.main), R.string.save_failed, Snackbar.LENGTH_LONG).show();
            return;
        }

        Intent result = new Intent();
        result.putExtra(InventoryActivity.EXTRA_ITEM_ID, newItemId);
        setResult(RESULT_OK, result);
        finish();
    }
}