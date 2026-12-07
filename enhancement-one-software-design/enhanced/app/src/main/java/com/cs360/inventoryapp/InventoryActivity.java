package com.cs360.inventoryapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;

// Main screen: displays the inventory list from InventoryViewModel and passes
// user actions (add, delete, item details, SMS alerts, logout) to it. All
// database work now happens in the ViewModel, off the main thread.
public class InventoryActivity extends AppCompatActivity implements InventoryAdapter.Listener {

    public static final String EXTRA_ITEM_ID = "com.cs360.inventoryapp.ITEM_ID";
    private static final long NO_ITEM = -1;

    private InventoryViewModel viewModel;
    private InventoryAdapter adapter;
    private RecyclerView recyclerInventory;
    private TextView textEmptyInventory;
    private View rootView;

    // ID of an item that was just added; once the reloaded list arrives,
    // the screen scrolls to it and checks its stock level
    private long newItemId = NO_ITEM;

    // Receives the new item's ID from Add Item, then asks the ViewModel to reload
    private final ActivityResultLauncher<Intent> addItemLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                Intent data = result.getData();
                if (result.getResultCode() != RESULT_OK || data == null) {
                    return;
                }
                newItemId = data.getLongExtra(EXTRA_ITEM_ID, NO_ITEM);
                viewModel.loadItems();
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_inventory);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        rootView = findViewById(R.id.main);
        textEmptyInventory = findViewById(R.id.textEmptyInventory);

        // Toolbar actions: bell opens stock alerts, log out returns to the login screen
        MaterialToolbar toolbar = findViewById(R.id.toolbarInventory);
        toolbar.setOnMenuItemClickListener(menuItem -> {
            int id = menuItem.getItemId();
            if (id == R.id.action_stock_alerts) {
                startActivity(new Intent(this, StockAlertsActivity.class));
                return true;
            } else if (id == R.id.action_log_out) {
                logOut();
                return true;
            }
            return false;
        });

        adapter = new InventoryAdapter(this);
        recyclerInventory = findViewById(R.id.recyclerInventory);
        recyclerInventory.setAdapter(adapter);

        ExtendedFloatingActionButton fabAddItem = findViewById(R.id.fabAddItem);
        fabAddItem.setOnClickListener(v ->
                addItemLauncher.launch(new Intent(this, AddItemActivity.class)));

        // Android keeps the same ViewModel when the screen rotates
        viewModel = new ViewModelProvider(this, InventoryViewModel.factory(this))
                .get(InventoryViewModel.class);

        // Redraw whenever the ViewModel publishes a new list
        viewModel.getItems().observe(this, this::showItems);

        // Confirm a delete once, then tell the ViewModel the message was shown
        viewModel.getDeletedItemName().observe(this, name -> {
            if (name != null) {
                Snackbar.make(rootView, getString(R.string.item_deleted, name),
                        Snackbar.LENGTH_SHORT).show();
                viewModel.onDeletedMessageShown();
            }
        });
    }

    // Reloads every time the screen appears, so changes made on other
    // screens, or before the app was closed, are always shown
    @Override
    protected void onResume() {
        super.onResume();
        viewModel.loadItems();
    }

    // Displays the list, then handles a newly added item if there is one
    private void showItems(List<InventoryItem> items) {
        adapter.submitList(items, () -> {
            textEmptyInventory.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
            if (newItemId != NO_ITEM) {
                InventoryItem newItem = findItem(items, newItemId);
                newItemId = NO_ITEM;
                if (newItem != null) {
                    announceNewItem(newItem);
                }
            }
        });
    }

    // Scrolls to the new item and shows a stock alert, or a simple confirmation
    private void announceNewItem(InventoryItem newItem) {
        scrollToItem(newItem.getId());
        boolean alertShown = StockAlerts.checkLevelChange(this, rootView,
                newItem.getName(), StockAlerts.NEW_ITEM, newItem.getQuantity());
        if (!alertShown) {
            Snackbar.make(rootView, getString(R.string.item_added, newItem.getName()),
                    Snackbar.LENGTH_SHORT).show();
        }
    }

    // Finds an item in the list already loaded, instead of querying the database again
    private static InventoryItem findItem(List<InventoryItem> items, long itemId) {
        for (InventoryItem item : items) {
            if (item.getId() == itemId) {
                return item;
            }
        }
        return null;
    }

    private void scrollToItem(long itemId) {
        int position = adapter.positionOf(itemId);
        if (position >= 0) {
            recyclerInventory.smoothScrollToPosition(position);
        }
    }

    // Tapping a row opens its detail screen, identified by database ID
    @Override
    public void onItemClick(InventoryItem item) {
        Intent intent = new Intent(this, ItemDetailActivity.class);
        intent.putExtra(EXTRA_ITEM_ID, item.getId());
        startActivity(intent);
    }

    // Delete: asks for confirmation first, since the removal is permanent
    @Override
    public void onDeleteClick(InventoryItem item) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.confirm_delete_title)
                .setMessage(getString(R.string.confirm_delete_message, item.getName()))
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, (dialog, which) -> viewModel.deleteItem(item))
                .show();
    }

    // Returns to the login screen and clears every screen behind it,
    // so Back cannot reopen the inventory after logging out
    private void logOut() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}