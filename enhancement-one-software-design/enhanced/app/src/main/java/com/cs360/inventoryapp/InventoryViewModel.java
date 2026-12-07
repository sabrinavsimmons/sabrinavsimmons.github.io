package com.cs360.inventoryapp;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// Holds the inventory screen's data and database work. The activity only
// displays the current list, so this logic can be unit tested without the
// user interface, and database reads run off the main thread.
public class InventoryViewModel extends ViewModel {

    // The item operations the ViewModel needs. ItemRepository implements
    // this, and tests can supply a simple fake instead of a real database.
    public interface Items {
        List<InventoryItem> getAllItems();

        boolean deleteItem(long id);
    }

    private final Items items;
    private final Executor executor;
    private final MutableLiveData<List<InventoryItem>> itemList =
            new MutableLiveData<>(new ArrayList<>());
    // Name of the item that was just deleted, so the screen can confirm it once
    private final MutableLiveData<String> deletedItemName = new MutableLiveData<>(null);

    InventoryViewModel(Items items, Executor executor) {
        this.items = items;
        this.executor = executor;
    }

    // The screen observes this list and redraws whenever it changes
    public LiveData<List<InventoryItem>> getItems() {
        return itemList;
    }

    // The screen observes this to show a confirmation after a delete
    public LiveData<String> getDeletedItemName() {
        return deletedItemName;
    }

    // Read: loads every item in the background, then publishes the list
    public void loadItems() {
        executor.execute(() -> itemList.postValue(items.getAllItems()));
    }

    // Delete: removes the item in the background, then publishes the updated
    // list and the deleted item's name for the confirmation message
    public void deleteItem(InventoryItem item) {
        if (item == null) {
            return;
        }
        executor.execute(() -> {
            if (items.deleteItem(item.getId())) {
                itemList.postValue(items.getAllItems());
                deletedItemName.postValue(item.getName());
            }
        });
    }

    // Called after the screen shows the confirmation, so it is not shown
    // again when the screen rotates
    public void onDeletedMessageShown() {
        deletedItemName.setValue(null);
    }

    @Override
    protected void onCleared() {
        // The ViewModel is finished for good, not just rotating, so stop its thread
        if (executor instanceof ExecutorService) {
            ((ExecutorService) executor).shutdown();
        }
    }

    // Tells Android how to build an InventoryViewModel with a real repository
    // and its own background thread
    public static ViewModelProvider.Factory factory(Context context) {
        ItemRepository repository = new ItemRepository(context.getApplicationContext());
        return new ViewModelProvider.Factory() {
            @NonNull
            @Override
            @SuppressWarnings("unchecked")
            public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
                return (T) new InventoryViewModel(repository, Executors.newSingleThreadExecutor());
            }
        };
    }
}