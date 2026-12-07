package com.cs360.inventoryapp;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

// Runs on a device or emulator to confirm create, read, update, and delete
// work against the real SQLite database. Each test removes its own data.
@RunWith(AndroidJUnit4.class)
public class ItemRepositoryTest {

    private ItemRepository repository;
    private long testItemId = -1;

    @Before
    public void setUp() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        repository = new ItemRepository(context);
    }

    @After
    public void tearDown() {
        if (testItemId != -1) {
            repository.deleteItem(testItemId);
        }
    }

    @Test
    public void createReadUpdateDelete() {
        // A unique name avoids colliding with items already in the database
        String name = "Test Item " + System.nanoTime();

        // Create
        testItemId = repository.addItem(name, 10);
        assertNotEquals(-1, testItemId);

        // Read
        InventoryItem item = repository.getItem(testItemId);
        assertNotNull(item);
        assertEquals(name, item.getName());
        assertEquals(10, item.getQuantity());
        assertTrue(repository.itemNameExists(name.toUpperCase()));

        // Update
        assertTrue(repository.updateQuantity(testItemId, 3));
        assertEquals(3, repository.getItem(testItemId).getQuantity());

        // Delete
        assertTrue(repository.deleteItem(testItemId));
        assertNull(repository.getItem(testItemId));
        testItemId = -1;
    }

    @Test
    public void negativeQuantityIsRejectedByDatabase() {
        // The CHECK constraint in the items table blocks negative quantities
        long id = repository.addItem("Negative Test " + System.nanoTime(), -1);
        assertEquals(-1, id);
    }
}