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

    // Create: validates both fields with the shared InputValidator, rejects
    // duplicate names, then inserts the item and returns its database ID to the grid
    private void saveItem() {
        String name = editItemName.getText() == null
                ? "" : editItemName.getText().toString().trim();
        String quantityText = editQuantity.getText() == null
                ? "" : editQuantity.getText().toString().trim();

        boolean valid = true;

        // Item name: required, length-limited, and not already in the inventory
        InputValidator.Result nameResult = InputValidator.checkItemName(name);
        if (nameResult == InputValidator.Result.EMPTY) {
            layoutItemName.setError(getString(R.string.item_name_required));
            valid = false;
        } else if (nameResult == InputValidator.Result.TOO_LONG) {
            layoutItemName.setError(getString(R.string.item_name_too_long,
                    InputValidator.MAX_ITEM_NAME_LENGTH));
            valid = false;
        } else if (itemRepository.itemNameExists(name)) {
            layoutItemName.setError(getString(R.string.item_name_exists));
            valid = false;
        } else {
            layoutItemName.setError(null);
        }

        // Quantity: validated in code instead of relying on the layout's
        // number keyboard and maxLength, so a layout change cannot cause a crash
        InputValidator.Result quantityResult = InputValidator.checkQuantity(quantityText);
        switch (quantityResult) {
            case EMPTY:
                layoutQuantity.setError(getString(R.string.quantity_required));
                valid = false;
                break;
            case NOT_A_NUMBER:
                layoutQuantity.setError(getString(R.string.quantity_not_number));
                valid = false;
                break;
            case OUT_OF_RANGE:
                layoutQuantity.setError(getString(R.string.quantity_out_of_range,
                        String.format(java.util.Locale.US, "%,d", InputValidator.MAX_QUANTITY)));
                valid = false;
                break;
            default:
                layoutQuantity.setError(null);
                break;
        }

        if (!valid) {
            return;
        }

        int quantity = InputValidator.parseQuantity(quantityText);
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