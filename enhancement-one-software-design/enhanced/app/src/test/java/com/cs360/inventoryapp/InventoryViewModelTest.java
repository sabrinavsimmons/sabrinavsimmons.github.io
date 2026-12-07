package com.cs360.inventoryapp;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

// Unit tests for the inventory screen's logic, run without a device or a real database
public class InventoryViewModelTest {

    // Makes LiveData update immediately during tests
    @Rule
    public InstantTaskExecutorRule instantTaskExecutorRule = new InstantTaskExecutorRule();

    // A fake item store that keeps items in a simple list
    private static class FakeItems implements InventoryViewModel.Items {
        final List<InventoryItem> stored = new ArrayList<>();

        @Override
        public List<InventoryItem> getAllItems() {
            return new ArrayList<>(stored);
        }

        @Override
        public boolean deleteItem(long id) {
            return stored.removeIf(item -> item.getId() == id);
        }
    }

    private FakeItems fakeItems;
    private InventoryViewModel viewModel;

    @Before
    public void setUp() {
        fakeItems = new FakeItems();
        fakeItems.stored.add(new InventoryItem(1, "Bolts", 50));
        fakeItems.stored.add(new InventoryItem(2, "Nuts", 3));
        // Runnable::run executes background work immediately, so tests stay simple
        viewModel = new InventoryViewModel(fakeItems, Runnable::run);
    }

    @Test
    public void startsWithAnEmptyListNotNull() {
        assertNotNull(viewModel.getItems().getValue());
        assertTrue(viewModel.getItems().getValue().isEmpty());
    }

    @Test
    public void loadItemsPublishesEveryItem() {
        viewModel.loadItems();
        assertEquals(2, viewModel.getItems().getValue().size());
    }

    @Test
    public void deleteRemovesTheItemAndPublishesItsName() {
        viewModel.loadItems();
        viewModel.deleteItem(new InventoryItem(1, "Bolts", 50));

        assertEquals(1, viewModel.getItems().getValue().size());
        assertEquals("Nuts", viewModel.getItems().getValue().get(0).getName());
        assertEquals("Bolts", viewModel.getDeletedItemName().getValue());
    }

    @Test
    public void failedDeleteChangesNothing() {
        viewModel.loadItems();
        viewModel.deleteItem(new InventoryItem(99, "Missing", 0));

        assertEquals(2, viewModel.getItems().getValue().size());
        assertNull(viewModel.getDeletedItemName().getValue());
    }

    @Test
    public void deletingNullIsIgnored() {
        viewModel.loadItems();
        viewModel.deleteItem(null);

        assertEquals(2, viewModel.getItems().getValue().size());
        assertNull(viewModel.getDeletedItemName().getValue());
    }

    @Test
    public void deleteMessageIsClearedAfterItIsShown() {
        viewModel.deleteItem(new InventoryItem(2, "Nuts", 3));
        viewModel.onDeletedMessageShown();

        assertNull(viewModel.getDeletedItemName().getValue());
    }
}